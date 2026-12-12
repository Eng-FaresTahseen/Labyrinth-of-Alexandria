/** The 8 compass points the server can send. */
export type Compass8 = 'N' | 'NE' | 'E' | 'SE' | 'S' | 'SW' | 'W' | 'NW';

export interface Hud {
  lives: number;
  x: number;
  y: number;
  turn: number;
  bearingDegrees: number;
  compass8: Compass8;
  gemsCollected: number;
  levelId: string;
}
