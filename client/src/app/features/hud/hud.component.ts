/*
 * HudComponent (VIEW)
 * Shows: lives (hearts + number), position (x, y), turn, compass arrow, gems collected, level.
 * Reads store signals: GameStore.hud (the TurnResult.hud / GET /hud projection) and
 *   GameStore.lastEvents (events of the last answer).
 * Forwards user actions: none.
 * The numbers are updated from the events with applyEvents (hud.reducer.ts); the compass
 * (bearingDegrees, compass8) always comes from the server HUD. If the reducer and the server
 * ever disagree, the server wins.
 */
import { ChangeDetectionStrategy, Component, inject, linkedSignal } from '@angular/core';
import { GameStore } from '../../services/game.store';
import { GameEvent, Hud } from '../../models';
import { applyEvents } from './hud.reducer';

function sameNumbers(a: Hud, b: Hud): boolean {
  return (
    a.lives === b.lives &&
    a.x === b.x &&
    a.y === b.y &&
    a.turn === b.turn &&
    a.gemsCollected === b.gemsCollected &&
    a.levelId === b.levelId
  );
}

@Component({
  selector: 'app-hud',
  templateUrl: './hud.component.html',
  styleUrl: './hud.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HudComponent {
  private readonly store = inject(GameStore);

  /** What the panel displays: previous HUD + events of the last answer, compass from the server. */
  protected readonly hud = linkedSignal<
    { server: Hud | null; events: GameEvent[] },
    Hud | null
  >({
    source: () => ({ server: this.store.hud(), events: this.store.lastEvents() }),
    computation: ({ server, events }, previous) => {
      if (server === null) return null;
      const base = previous?.value ?? server;
      if (events.length === 0) return server;
      const fromEvents: Hud = {
        ...applyEvents(base, events),
        bearingDegrees: server.bearingDegrees,
        compass8: server.compass8,
      };
      if (!sameNumbers(fromEvents, server)) {
        console.warn('HUD reducer and server HUD differ; showing the server HUD', fromEvents, server);
        return server;
      }
      return fromEvents;
    },
  });

  protected hearts(lives: number): number[] {
    return Array.from({ length: Math.max(0, lives) }, (_, i) => i);
  }
}
