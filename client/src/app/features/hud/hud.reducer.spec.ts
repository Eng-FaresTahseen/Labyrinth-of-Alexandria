import { applyEvents } from './hud.reducer';
import { GameEvent, Hud } from '../../models';

const base: Hud = {
  lives: 3,
  x: 1,
  y: 1,
  turn: 4,
  bearingDegrees: 90,
  compass8: 'E',
  gemsCollected: 0,
  levelId: 'easy',
};
const p = { gameId: 'g1', turn: 5 };

describe('applyEvents', () => {
  it('HeroMoved sets the position to "to" and the turn', () => {
    const e: GameEvent = { type: 'HeroMoved', payload: { ...p, from: { x: 1, y: 1 }, to: { x: 2, y: 1 } } };
    expect(applyEvents(base, [e])).toEqual({ ...base, x: 2, y: 1, turn: 5 });
  });

  it('TeleportedThroughLoophole sets the position to "to"', () => {
    const e: GameEvent = {
      type: 'TeleportedThroughLoophole',
      payload: { ...p, from: { x: 1, y: 1 }, to: { x: 7, y: 5 } },
    };
    expect(applyEvents(base, [e])).toEqual({ ...base, x: 7, y: 5, turn: 5 });
  });

  it('LifeLost sets lives and the respawn position', () => {
    const e: GameEvent = {
      type: 'LifeLost',
      payload: { ...p, cause: 'ENEMY', livesLeft: 2, respawnAt: { x: 0, y: 0 } },
    };
    expect(applyEvents(base, [e])).toEqual({ ...base, lives: 2, x: 0, y: 0, turn: 5 });
  });

  it('GemCollected sets lives and gems', () => {
    const e: GameEvent = { type: 'GemCollected', payload: { ...p, lives: 4, gemsCollected: 1 } };
    expect(applyEvents(base, [e])).toEqual({ ...base, lives: 4, gemsCollected: 1, turn: 5 });
  });

  it('GemSpawned changes no number except the turn', () => {
    const e: GameEvent = { type: 'GemSpawned', payload: { ...p, at: { x: 3, y: 3 } } };
    expect(applyEvents(base, [e])).toEqual({ ...base, turn: 5 });
  });

  it('TurnCompleted only sets the turn', () => {
    const e: GameEvent = { type: 'TurnCompleted', payload: p };
    expect(applyEvents(base, [e])).toEqual({ ...base, turn: 5 });
  });

  it('GameEnded changes no number except the turn', () => {
    const e: GameEvent = {
      type: 'GameEnded',
      payload: {
        ...p,
        status: 'WON',
        score: { gemsCollected: 1, turnsTaken: 5, livesRemaining: 3, elapsedSeconds: 2 },
      },
    };
    expect(applyEvents(base, [e])).toEqual({ ...base, turn: 5 });
  });

  it('applies several events in order (move, life lost, turn completed)', () => {
    const events: GameEvent[] = [
      { type: 'HeroMoved', payload: { ...p, from: { x: 1, y: 1 }, to: { x: 2, y: 1 } } },
      { type: 'LifeLost', payload: { ...p, cause: 'WELL', livesLeft: 2, respawnAt: { x: 0, y: 0 } } },
      { type: 'TurnCompleted', payload: p },
    ];
    expect(applyEvents(base, events)).toEqual({ ...base, x: 0, y: 0, lives: 2, turn: 5 });
  });

  it('returns an equal HUD for no events and never mutates its input', () => {
    const copy = { ...base };
    const result = applyEvents(base, []);
    expect(result).toEqual(base);
    expect(base).toEqual(copy);
  });

  it('never touches the compass fields', () => {
    const e: GameEvent = { type: 'HeroMoved', payload: { ...p, from: { x: 1, y: 1 }, to: { x: 2, y: 1 } } };
    const r = applyEvents(base, [e]);
    expect(r.bearingDegrees).toBe(90);
    expect(r.compass8).toBe('E');
  });
});
