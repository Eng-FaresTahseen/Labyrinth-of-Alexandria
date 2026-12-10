import { Position } from './position';
import { Score } from './score';

/** Fields every event payload carries. */
export interface EventPayloadBase {
  gameId: string;
  turn: number;
}

export interface HeroMoved {
  type: 'HeroMoved';
  payload: EventPayloadBase & { from: Position; to: Position };
}

export interface LifeLost {
  type: 'LifeLost';
  payload: EventPayloadBase & {
    cause: 'ENEMY' | 'WELL';
    livesLeft: number;
    respawnAt: Position;
  };
}

export interface GemCollected {
  type: 'GemCollected';
  payload: EventPayloadBase & { lives: number; gemsCollected: number };
}

export interface GemSpawned {
  type: 'GemSpawned';
  payload: EventPayloadBase & { at: Position };
}

export interface TeleportedThroughLoophole {
  type: 'TeleportedThroughLoophole';
  payload: EventPayloadBase & { from: Position; to: Position };
}

export interface TurnCompleted {
  type: 'TurnCompleted';
  payload: EventPayloadBase;
}

export interface GameEnded {
  type: 'GameEnded';
  payload: EventPayloadBase & { status: 'WON' | 'LOST'; score: Score };
}

/** Lifecycle event: never inside a move answer, modelled for the complete domain-event union. */
export interface GameStarted {
  type: 'GameStarted';
  payload: EventPayloadBase & {
    lives: number;
    hero: Position;
    exits: Position[];
    levelId: string;
  };
}

/** Lifecycle event: never inside a move answer. */
export interface GameDeleted {
  type: 'GameDeleted';
  payload: EventPayloadBase;
}

/** Discriminated union on `type`: the compiler knows the payload of each event. */
export type GameEvent =
  | HeroMoved
  | LifeLost
  | GemCollected
  | GemSpawned
  | TeleportedThroughLoophole
  | TurnCompleted
  | GameEnded
  | GameStarted
  | GameDeleted;
