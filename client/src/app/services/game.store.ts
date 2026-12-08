// PLACEHOLDER written by the Leader so the HUD compiles. Role B owns this file and replaces it
// with the real store (start / move / restart / newGame / load). Keep these signal names:
// the HUD, the board and the feedback component all read them.
import { Injectable, signal } from '@angular/core';
import { GameEvent, GameState, Hud } from '../models';

@Injectable({ providedIn: 'root' })
export class GameStore {
  readonly state = signal<GameState | null>(null);
  readonly hud = signal<Hud | null>(null);
  readonly lastEvents = signal<GameEvent[]>([]);
  readonly error = signal<string | null>(null);
  readonly busy = signal(false);
}
