/*
 * EventFeedbackComponent (VIEW)
 * Shows: short messages for what just happened (enemy hit, well, gem collected, new gem,
 *   loophole), with a shake on LifeLost and a flash on TeleportedThroughLoophole.
 * Plays a sound when the hero dies (enemy / well) and a longer one on the last life.
 * Reads store signals: GameStore.lastEvents (the events of the last move answer).
 * Forwards user actions: none.
 * It decides no rule: it only translates the server's events into text.
 */
import { ChangeDetectionStrategy, Component, computed, effect, inject } from '@angular/core';
import { GameEvent, LifeLost } from '../../models';
import { GameStore } from '../../services/game.store';
import { SoundService } from '../../services/sound.service';

/** How many feedback lines are shown at most. */
const MAX_ITEMS = 5;

interface FeedbackItem {
  /** turn + type + index: changes on every new answer so the CSS animation replays. */
  key: string;
  message: string;
  animation: 'shake' | 'flash' | '';
}

function describe(
  event: GameEvent,
): { message: string; animation: FeedbackItem['animation'] } | null {
  switch (event.type) {
    case 'LifeLost':
      return {
        message: event.payload.cause === 'ENEMY' ? 'An enemy hit you!' : 'You fell into a well.',
        animation: 'shake',
      };
    case 'GemCollected':
      return { message: 'Gem collected.', animation: '' };
    case 'GemSpawned':
      return { message: 'A new gem appeared.', animation: '' };
    case 'TeleportedThroughLoophole':
      return { message: 'You went through a loophole.', animation: 'flash' };
    default:
      return null; // HeroMoved, TurnCompleted, GameEnded...: no message here
  }
}

@Component({
  selector: 'app-event-feedback',
  templateUrl: './event-feedback.component.html',
  styleUrl: './event-feedback.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EventFeedbackComponent {
  private readonly store = inject(GameStore);
  private readonly sound = inject(SoundService);

  protected readonly items = computed<FeedbackItem[]>(() => {
    const items: FeedbackItem[] = [];
    this.store.lastEvents().forEach((event, index) => {
      const info = describe(event);
      if (info !== null) {
        items.push({ key: `${event.payload.turn}-${event.type}-${index}`, ...info });
      }
    });
    return items.slice(-MAX_ITEMS);
  });

  constructor() {
    // Runs once per move answer (lastEvents gets a new array each time).
    effect(() => {
      const events = this.store.lastEvents();
      const death = events.find((e): e is LifeLost => e.type === 'LifeLost');
      if (death === undefined) return;

      const lost = events.some((e) => e.type === 'GameEnded' && e.payload.status === 'LOST');
      if (lost) this.sound.gameOver();
      else if (death.payload.cause === 'WELL') this.sound.wellFall();
      else this.sound.enemyHit();
    });
  }
}
