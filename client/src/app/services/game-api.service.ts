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

/**
 * GameApiService (MODEL ACCESS, HTTP only).
 * One method per REST endpoint, each returns a typed Observable.
 * It keeps no state, decides no rule and never retries; errors go through the error interceptor.
 */
@Injectable({ providedIn: 'root' })
export class GameApiService {
  private readonly http = inject(HttpClient);

  getMazes(): Observable<MazeSummary[]> {
    return this.http.get<MazeSummary[]>(`${environment.apiBaseUrl}/mazes`);
  }

  getLevels(): Observable<Level[]> {
    return this.http.get<Level[]>(`${environment.apiBaseUrl}/levels`);
  }

  startGame(request: StartGameRequest): Observable<GameState> {
    // seed is omitted (not null, not '') when the caller does not give one.
    const { seed, ...rest } = request;
    const body: StartGameRequest = seed === undefined ? rest : { ...rest, seed };
    return this.http.post<GameState>(`${environment.apiBaseUrl}/games`, body);
  }

  getGame(id: string): Observable<GameState> {
    return this.http.get<GameState>(this.gameUrl(id));
  }

  move(id: string, direction: Direction): Observable<TurnResult> {
    const body: MoveRequest = { direction };
    return this.http.post<TurnResult>(`${this.gameUrl(id)}/moves`, body);
  }

  /** Only for the one-time restore after a page reload; a move answer already carries the HUD. */
  getHud(id: string): Observable<Hud> {
    return this.http.get<Hud>(`${this.gameUrl(id)}/hud`);
  }

  restart(id: string): Observable<GameState> {
    return this.http.post<GameState>(`${this.gameUrl(id)}/restart`, null);
  }

  deleteGame(id: string): Observable<void> {
    return this.http.delete<void>(this.gameUrl(id));
  }

  private gameUrl(id: string): string {
    return `${environment.apiBaseUrl}/games/${encodeURIComponent(id)}`;
  }
}
