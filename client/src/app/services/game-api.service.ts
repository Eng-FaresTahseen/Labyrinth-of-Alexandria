/*
 * GameApiService (model access / HTTP only)
 * One method per REST endpoint, each returning a typed Observable. It holds no state:
 * GameStore keeps the game. Errors are normalised to ErrorBody by core/error.interceptor.ts.
 */
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../core/environment';
import {
  Direction,
  GameState,
  Hud,
  Level,
  MazeSummary,
  MoveRequest,
  StartGameRequest,
  TurnResult,
} from '../models';

@Injectable({ providedIn: 'root' })
export class GameApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  /** GET /mazes */
  getMazes(): Observable<MazeSummary[]> {
    return this.http.get<MazeSummary[]>(`${this.base}/mazes`);
  }

  /** GET /levels */
  getLevels(): Observable<Level[]> {
    return this.http.get<Level[]>(`${this.base}/levels`);
  }

  /** POST /games (the seed is optional and must be a number or absent). */
  startGame(request: StartGameRequest): Observable<GameState> {
    return this.http.post<GameState>(`${this.base}/games`, request);
  }

  /** GET /games/{id} */
  getGame(id: string): Observable<GameState> {
    return this.http.get<GameState>(this.gameUrl(id));
  }

  /** POST /games/{id}/moves */
  move(id: string, direction: Direction): Observable<TurnResult> {
    const body: MoveRequest = { direction };
    return this.http.post<TurnResult>(`${this.gameUrl(id)}/moves`, body);
  }

  /** GET /games/{id}/hud (used after a start or a page reload; moves already carry the HUD). */
  getHud(id: string): Observable<Hud> {
    return this.http.get<Hud>(`${this.gameUrl(id)}/hud`);
  }

  /** POST /games/{id}/restart (same id, maze, level and seed). */
  restart(id: string): Observable<GameState> {
    return this.http.post<GameState>(`${this.gameUrl(id)}/restart`, null);
  }

  /** DELETE /games/{id} */
  deleteGame(id: string): Observable<void> {
    return this.http.delete<void>(this.gameUrl(id));
  }

  private gameUrl(id: string): string {
    return `${this.base}/games/${encodeURIComponent(id)}`;
  }
}
