import { TestBed } from '@angular/core/testing';
import { Observable, of, throwError } from 'rxjs';
import { GameEvent, GameState, Hud, TurnResult } from '../models';
import { GameApiService } from './game-api.service';
import { GameStore } from './game.store';

const state = (over: Partial<GameState> = {}): GameState => ({
  gameId: 'g1', status: 'IN_PROGRESS', playerName: 'p', levelId: 'easy', turn: 0, width: 3, height: 3,
  grid: ['###', 'S.E', '###'], hero: { x: 0, y: 1 }, lives: 3, enemies: [], gems: [], gemsCollected: 0,
  score: null, ...over,
});
const hud0: Hud = { lives: 3, x: 0, y: 1, turn: 0, bearingDegrees: 90, compass8: 'E', gemsCollected: 0, levelId: 'easy' };
const failure = (status: number, message: string) =>
  throwError(() => ({ status, message, error: 'x', timestamp: '', path: '' }));
const moved: GameEvent[] = [
  { type: 'HeroMoved', payload: { gameId: 'g1', turn: 1, from: { x: 0, y: 1 }, to: { x: 1, y: 1 } } },
];

function makeApi() {
  return {
    startGame: vi.fn((_request: unknown) => of(state())),
    getHud: vi.fn((_id: string) => of(hud0)),
    getGame: vi.fn((_id: string) => of(state())),
    move: vi.fn((_id: string, _direction: string): Observable<TurnResult> =>
      of({ state: state({ turn: 1, hero: { x: 1, y: 1 } }), events: moved, hud: { ...hud0, x: 1, turn: 1 } })),
    restart: vi.fn((_id: string) => of(state())),
    deleteGame: vi.fn((_id: string) => of(undefined)),
  };
}

describe('GameStore', () => {
  let api: ReturnType<typeof makeApi>;
  let store: GameStore;

  beforeEach(() => {
    api = makeApi();
    TestBed.configureTestingModule({ providers: [{ provide: GameApiService, useValue: api }] });
    store = TestBed.inject(GameStore);
  });

  it('start stores the game and its HUD and returns the id', async () => {
    expect(await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' })).toBe('g1');
    expect(store.state()?.gameId).toBe('g1');
    expect(store.hud()?.turn).toBe(0);
    expect(store.lastEvents()).toEqual([]);
    expect(store.busy()).toBe(false);
  });

  it('start never sends an invalid seed, but keeps a valid one', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy', seed: NaN });
    expect(api.startGame.mock.calls[0][0]).not.toHaveProperty('seed');
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy', seed: 42 });
    expect((api.startGame.mock.calls[1][0] as { seed?: number }).seed).toBe(42);
  });

  it('start failure sets the error and returns null', async () => {
    api.startGame.mockReturnValue(failure(404, 'No maze x'));
    expect(await store.start({ playerName: 'p', mazeId: 'x', levelId: 'easy' })).toBeNull();
    expect(store.error()).toBe('No maze x');
    expect(store.state()).toBeNull();
  });

  it('a move updates state, events and HUD from the server answer', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    await store.move('RIGHT');
    expect(api.move).toHaveBeenCalledWith('g1', 'RIGHT');
    expect(store.state()?.turn).toBe(1);
    expect(store.lastEvents()).toEqual(moved);
    expect(store.hud()?.x).toBe(1);
  });

  it('a 400 (wall) leaves the state unchanged and only sets the error', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    const before = store.state();
    api.move.mockReturnValue(failure(400, 'Wall at (0,0)'));
    await store.move('UP');
    expect(store.state()).toBe(before);
    expect(store.error()).toBe('Wall at (0,0)');
    expect(store.busy()).toBe(false);
  });

  it('a successful move clears the previous error', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    api.move.mockReturnValueOnce(failure(400, 'Wall'));
    await store.move('UP');
    await store.move('RIGHT');
    expect(store.error()).toBeNull();
  });

  it('a move while another request is running is ignored', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    let release: () => void = () => undefined;
    api.move.mockReturnValueOnce(
      new Observable<TurnResult>((subscriber) => {
        release = () => {
          subscriber.next({ state: state({ turn: 1 }), events: [], hud: { ...hud0, turn: 1 } });
          subscriber.complete();
        };
      }),
    );
    const first = store.move('RIGHT');
    await store.move('LEFT');
    expect(api.move).toHaveBeenCalledTimes(1);
    release();
    await first;
    expect(store.busy()).toBe(false);
  });

  it('does not send moves when there is no game or the game is over', async () => {
    await store.move('RIGHT');
    expect(api.move).not.toHaveBeenCalled();
    api.startGame.mockReturnValue(of(state({ status: 'WON' })));
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    await store.move('RIGHT');
    expect(api.move).not.toHaveBeenCalled();
  });

  it('a 409 reloads the real state of the finished game', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    api.move.mockReturnValue(failure(409, 'Game g1 is over'));
    api.getGame.mockReturnValue(of(state({ status: 'LOST' })));
    await store.move('RIGHT');
    expect(store.state()?.status).toBe('LOST');
    expect(store.error()).toBe('Game g1 is over');
  });

  it('restart clears the old events before showing the fresh game', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    await store.move('RIGHT');
    await store.restart();
    expect(api.restart).toHaveBeenCalledWith('g1');
    expect(store.lastEvents()).toEqual([]);
    expect(store.state()?.turn).toBe(0);
  });

  it('newGame deletes the game on the server and clears everything', async () => {
    await store.start({ playerName: 'p', mazeId: 'm', levelId: 'easy' });
    await store.newGame();
    expect(api.deleteGame).toHaveBeenCalledWith('g1');
    expect(store.state()).toBeNull();
    expect(store.hud()).toBeNull();
  });

  it('load reads the game and the HUD after a page reload', async () => {
    expect(await store.load('g1')).toBe(true);
    expect(store.state()?.gameId).toBe('g1');
    expect(store.hud()).not.toBeNull();
  });

  it('load of a missing game resolves to false and sets the error', async () => {
    api.getGame.mockReturnValue(failure(404, 'No game with id nope'));
    expect(await store.load('nope')).toBe(false);
    expect(store.error()).toBe('No game with id nope');
    expect(store.state()).toBeNull();
  });
});
