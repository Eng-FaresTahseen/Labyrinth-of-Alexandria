import { GameEvent, Hud } from '../../models';

/**
 * Pure function: applies the events of ONE turn, in order, to the previous HUD.
 * It only copies numbers that the events carry; it decides no rule and computes no bearing.
 * bearingDegrees / compass8 are NOT touched here: they come from TurnResult.hud.
 */
export function applyEvents(hud: Hud, events: readonly GameEvent[]): Hud {
  let next: Hud = { ...hud };
  for (const event of events) {
    switch (event.type) {
      case 'HeroMoved':
      case 'TeleportedThroughLoophole':
        next = { ...next, x: event.payload.to.x, y: event.payload.to.y };
        break;
      case 'LifeLost':
        next = {
          ...next,
          lives: event.payload.livesLeft,
          x: event.payload.respawnAt.x,
          y: event.payload.respawnAt.y,
        };
        break;
      case 'GemCollected':
        next = {
          ...next,
          lives: event.payload.lives,
          gemsCollected: event.payload.gemsCollected,
        };
        break;
      case 'GemSpawned':
      case 'TurnCompleted':
      case 'GameEnded':
        break;
    }
    next = { ...next, turn: event.payload.turn };
  }
  return next;
}
