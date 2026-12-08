import { GameEvent } from './game-event';
import { GameState } from './game-state';
import { Hud } from './hud';

export interface TurnResult {
  state: GameState;
  events: GameEvent[];
  hud: Hud;
}
