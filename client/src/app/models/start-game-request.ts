export interface StartGameRequest {
  playerName: string;
  mazeId: string;
  levelId: string;
  /** Optional: send a number or leave it out, never null or ''. */
  seed?: number;
}
