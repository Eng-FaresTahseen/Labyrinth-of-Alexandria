import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../core/environment';
import { GameApiService } from './game-api.service';

describe('GameApiService', () => {
  const base = environment.apiBaseUrl;
  let api: GameApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(GameApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getMazes -> GET /mazes', () => {
    api.getMazes().subscribe();
    const req = http.expectOne(`${base}/mazes`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getLevels -> GET /levels', () => {
    api.getLevels().subscribe();
    const req = http.expectOne(`${base}/levels`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('startGame -> POST /games with the request body', () => {
    const body = { playerName: 'Ana', mazeId: 'm', levelId: 'easy', seed: 7 };
    api.startGame(body).subscribe();
    const req = http.expectOne(`${base}/games`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });

  it('getGame -> GET /games/{id}', () => {
    api.getGame('g1').subscribe();
    const req = http.expectOne(`${base}/games/g1`);
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('move -> POST /games/{id}/moves with {direction}', () => {
    api.move('g1', 'LEFT').subscribe();
    const req = http.expectOne(`${base}/games/g1/moves`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ direction: 'LEFT' });
    req.flush({});
  });

  it('getHud -> GET /games/{id}/hud', () => {
    api.getHud('g1').subscribe();
    const req = http.expectOne(`${base}/games/g1/hud`);
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('restart -> POST /games/{id}/restart', () => {
    api.restart('g1').subscribe();
    const req = http.expectOne(`${base}/games/g1/restart`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('deleteGame -> DELETE /games/{id}', () => {
    api.deleteGame('g1').subscribe();
    const req = http.expectOne(`${base}/games/g1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('encodes the id inside the URL', () => {
    api.getGame('a/b').subscribe();
    http.expectOne(`${base}/games/a%2Fb`).flush({});
  });
});
