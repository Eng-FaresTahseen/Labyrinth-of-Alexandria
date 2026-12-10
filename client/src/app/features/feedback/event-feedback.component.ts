/*
 * EventFeedbackComponent (VIEW)
 * Shows what happened in the last turn as short messages (life lost, gem, loophole, game end).
 * Reads store signal: GameStore.lastEvents. Forwards user actions: none.
 * Pure decoration: it states no rule, it only describes the events the server sent.
 */
import { Component, computed, inject } from '@angular/core';
import { GameEvent } from '../../models';
import { GameStore } from '../../services/game.store';

export interface FeedbackMessage {
  key: string;
  kind: 'danger' | 'good' | 'info';
  text: string;
}

/** Text and colour of one event, or null for events that need no message. */
export function describeEvent(event: GameEvent): { kind: FeedbackMessage['kind']; text: string } | null {
  switch (event.type) {
    case 'LifeLost':
      return {
        kind: 'danger',
        text:
          (event.payload.cause === 'ENEMY' ? 'An enemy hit you!' : 'You fell into a well!') +
          ` Lives left: ${event.payload.livesLeft}`,
      };
    case 'GemCollected':
      return {
        kind: 'good',
        text: `Gem collected! Lives: ${event.payload.lives}, gems: ${event.payload.gemsCollected}`,
      };
    case 'GemSpawned':
      return { kind: 'info', text: 'A new gem appeared' };
    case 'TeleportedThroughLoophole':
      return { kind: 'info', text: 'You went through a loophole' };
    case 'GameEnded':
      return event.payload.status === 'WON'
        ? { kind: 'good', text: 'You reached the exit!' }
        : { kind: 'danger', text: 'You ran out of lives' };
    case 'HeroMoved':
    case 'TurnCompleted':
      return null;
  }
}

@Component({
  selector: 'app-event-feedback',
  templateUrl: './event-feedback.component.html',
  styleUrl: './event-feedback.component.css',
})
export class EventFeedbackComponent {
  private readonly store = inject(GameStore);

  protected readonly messages = computed<FeedbackMessage[]>(() =>
    this.store.lastEvents().flatMap((event, index) => {
      const described = describeEvent(event);
      return described === null
        ? []
        : [{ key: `${event.payload.turn}-${index}-${event.type}`, ...described }];
    }),
  );
}
