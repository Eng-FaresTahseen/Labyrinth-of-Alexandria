import { Position } from './position';
import { Score } from './score';

export type GameStatus = 'IN_PROGRESS' | 'WON' | 'LOST';

export interface GameState {
  gameId: string;
  status: GameStatus;
  playerName: string;
  levelId: string;
  turn: number;
  width: number;
  height: number;
  /** One string per row; chars: # . S E O L. Row y is grid[y], column x is grid[y][x]. */
  grid: string[];
  hero: Position;
  lives: number;
  enemies: Position[];
  gems: Position[];
  gemsCollected: number;
  /** null while IN_PROGRESS */
  score: Score | null;
}
