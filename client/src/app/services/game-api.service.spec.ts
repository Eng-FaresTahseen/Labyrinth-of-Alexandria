import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../core/environment';
import { GameState, Hud, Level, MazeSummary, StartGameRequest, TurnResult } from '../models';
import { GameApiService } from './game-api.service';

const base = environment.apiBaseUrl;

const state: GameState = {
  gameId: 'g1',
  status: 'IN_PROGRESS',
  playerName: 'Player',
  levelId: 'easy',
  turn: 0,
  width: 3,
  height: 3,
  grid: ['###', '#S#', '###'],
  hero: { x: 1, y: 1 },
  lives: 3,
  enemies: [],
  gems: [],
  gemsCollected: 0,
  score: null,
};
const hud: Hud = {
  lives: 3,
  x: 1,
  y: 1,
  turn: 0,
  bearingDegrees: 0,
  compass8: 'N',
  gemsCollected: 0,
  levelId: 'easy',
};

describe('GameApiService', () => {
  let api: GameApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(GameApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getMazes: GET /mazes', () => {
    const mazes: MazeSummary[] = [{ id: 'm', name: 'Maze', width: 8, height: 8 }];
    let result: MazeSummary[] | undefined;
    api.getMazes().subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/mazes`);
    expect(req.request.method).toBe('GET');
    req.flush(mazes);
    expect(result).toEqual(mazes);
  });

  it('getLevels: GET /levels', () => {
    const levels: Level[] = [{ id: 'easy', displayName: 'Easy', enemyCount: 1 }];
    let result: Level[] | undefined;
    api.getLevels().subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/levels`);
    expect(req.request.method).toBe('GET');
    req.flush(levels);
    expect(result).toEqual(levels);
  });

  it('startGame: POST /games with the body including the seed', () => {
    const request: StartGameRequest = { playerName: 'Ann', mazeId: 'm', levelId: 'easy', seed: 7 };
    let result: GameState | undefined;
    api.startGame(request).subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/games`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(state, { status: 201, statusText: 'Created' });
    expect(result).toEqual(state);
  });

  it('startGame: omits seed when it is undefined (never null or empty)', () => {
    api.startGame({ playerName: 'Ann', mazeId: 'm', levelId: 'easy', seed: undefined }).subscribe();
    const req = http.expectOne(`${base}/games`);
    expect(req.request.body).toEqual({ playerName: 'Ann', mazeId: 'm', levelId: 'easy' });
    expect('seed' in (req.request.body as object)).toBe(false);
    expect(JSON.stringify(req.request.body)).not.toContain('seed');
    req.flush(state);
  });

  it('getGame: GET /games/{id}', () => {
    let result: GameState | undefined;
    api.getGame('g1').subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/games/g1`);
    expect(req.request.method).toBe('GET');
    req.flush(state);
    expect(result).toEqual(state);
  });

  it('move: POST /games/{id}/moves with { direction }', () => {
    const turn: TurnResult = { state, events: [], hud };
    let result: TurnResult | undefined;
    api.move('g1', 'UP').subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/games/g1/moves`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ direction: 'UP' });
    req.flush(turn);
    expect(result).toEqual(turn);
  });

  it('move: sends one request only (no extra GET /hud)', () => {
    api.move('g1', 'LEFT').subscribe();
    http.expectOne(`${base}/games/g1/moves`).flush({ state, events: [], hud });
    // afterEach -> http.verify() fails if any other request was made
  });

  it('getHud: GET /games/{id}/hud', () => {
    let result: Hud | undefined;
    api.getHud('g1').subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/games/g1/hud`);
    expect(req.request.method).toBe('GET');
    req.flush(hud);
    expect(result).toEqual(hud);
  });

  it('restart: POST /games/{id}/restart', () => {
    let result: GameState | undefined;
    api.restart('g1').subscribe((r) => (result = r));
    const req = http.expectOne(`${base}/games/g1/restart`);
    expect(req.request.method).toBe('POST');
    req.flush(state);
    expect(result).toEqual(state);
  });

  it('deleteGame: DELETE /games/{id} and handles 204 no content', () => {
    let done = false;
    api.deleteGame('g1').subscribe({ complete: () => (done = true) });
    const req = http.expectOne(`${base}/games/g1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBe(true);
  });

  it('encodes the game id in the path', () => {
    api.getGame('a/b c').subscribe();
    http.expectOne(`${base}/games/a%2Fb%20c`).flush(state);
  });
});
