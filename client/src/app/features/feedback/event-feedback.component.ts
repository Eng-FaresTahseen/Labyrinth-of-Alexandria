/*
 * EventFeedbackComponent (VIEW)
 * Shows: short messages for what just happened (enemy hit, well, gem collected, new gem,
 *   loophole), with a shake on LifeLost and a flash on TeleportedThroughLoophole.
 * Reads store signals: GameStore.lastEvents (the events of the last move answer).
 * Forwards user actions: none.
 * It decides no rule: it only translates the server's events into text.
 */
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { GameEvent } from '../../models';
import { GameStore } from '../../services/game.store';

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
}
