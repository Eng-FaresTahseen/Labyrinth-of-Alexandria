/*
 * GameStore (CONTROLLER: holds the current game and runs the move flow)
 * Signals read by the views: state (board, game over), hud (HUD), lastEvents (HUD + feedback),
 * error (messages), busy (buttons, key repeat).
 * It sends the player's direction to the server and stores what the server answers.
 * It decides no game rule: a wall bump is a 400 from the server, and "game over" is state.status.
 */
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Direction, GameEvent, GameState, Hud, StartGameRequest } from '../models';
import { GameApiService } from './game-api.service';

interface Failure {
  status: number | null;
  message: string;
}

/** Reads the ErrorBody produced by the HTTP interceptor (or any thrown value) safely. */
function failureOf(error: unknown): Failure {
  if (typeof error === 'object' && error !== null) {
    const candidate = error as { status?: unknown; message?: unknown };
    return {
      status: typeof candidate.status === 'number' ? candidate.status : null,
      message: typeof candidate.message === 'string' ? candidate.message : 'Unexpected error',
    };
  }
  return { status: null, message: 'Unexpected error' };
}

@Injectable({ providedIn: 'root' })
export class GameStore {
  private readonly api = inject(GameApiService);

  readonly state = signal<GameState | null>(null);
  readonly hud = signal<Hud | null>(null);
  readonly lastEvents = signal<GameEvent[]>([]);
  readonly error = signal<string | null>(null);
  readonly busy = signal(false);

  /** Starts a game; resolves to its id, or null if the server refused (see `error`). */
  async start(request: StartGameRequest): Promise<string | null> {
    if (this.busy()) return null;
    this.busy.set(true);
    try {
      const state = await firstValueFrom(this.api.startGame(this.withValidSeed(request)));
      const hud = await firstValueFrom(this.api.getHud(state.gameId));
      this.show(state, hud, []);
      return state.gameId;
    } catch (e) {
      this.error.set(failureOf(e).message);
      return null;
    } finally {
      this.busy.set(false);
    }
  }

  /**
   * Sends one move. Ignored while another request is running, or when there is no running game.
   * A 400 (wall) leaves everything as it was and only sets `error`.
   */
  async move(direction: Direction): Promise<void> {
    const current = this.state();
    if (current === null || current.status !== 'IN_PROGRESS' || this.busy()) return;
    this.busy.set(true);
    try {
      const result = await firstValueFrom(this.api.move(current.gameId, direction));
      this.lastEvents.set(result.events);
      this.state.set(result.state);
      this.hud.set(result.hud);
      this.error.set(null);
    } catch (e) {
      const failure = failureOf(e);
      this.error.set(failure.message);
      if (failure.status === 409) {
        await this.refresh(current.gameId); // the game was already over: show its real state
      } else if (failure.status === 404) {
        this.clear(); // the server forgot this game (for example it was restarted)
        this.error.set(failure.message);
      }
    } finally {
      this.busy.set(false);
    }
  }

  /** Restarts the current game (same id, maze, level and seed). */
  async restart(): Promise<void> {
    const current = this.state();
    if (current === null || this.busy()) return;
    this.busy.set(true);
    try {
      const state = await firstValueFrom(this.api.restart(current.gameId));
      const hud = await firstValueFrom(this.api.getHud(state.gameId));
      this.show(state, hud, []);
    } catch (e) {
      this.error.set(failureOf(e).message);
    } finally {
      this.busy.set(false);
    }
  }

  /** Forgets the current game and deletes it on the server. The UI is cleared first. */
  async newGame(): Promise<void> {
    const current = this.state();
    this.clear();
    if (current === null) return;
    try {
      await firstValueFrom(this.api.deleteGame(current.gameId));
    } catch {
      // already gone on the server: nothing to do
    }
  }

  /** Loads a game after a page reload. Resolves to false (and sets `error`) if it does not exist. */
  async load(id: string): Promise<boolean> {
    if (this.busy()) return false;
    this.busy.set(true);
    try {
      const state = await firstValueFrom(this.api.getGame(id));
      const hud = await firstValueFrom(this.api.getHud(id));
      this.show(state, hud, []);
      return true;
    } catch (e) {
      this.clear();
      this.error.set(failureOf(e).message);
      return false;
    } finally {
      this.busy.set(false);
    }
  }

  private async refresh(id: string): Promise<void> {
    try {
      const state = await firstValueFrom(this.api.getGame(id));
      const hud = await firstValueFrom(this.api.getHud(id));
      this.lastEvents.set([]);
      this.state.set(state);
      this.hud.set(hud);
    } catch {
      // keep what we have; `error` already explains the failure
    }
  }

  /** Events are cleared BEFORE the new HUD arrives, so the HUD never mixes old events with a new game. */
  private show(state: GameState, hud: Hud, events: GameEvent[]): void {
    this.lastEvents.set(events);
    this.state.set(state);
    this.hud.set(hud);
    this.error.set(null);
  }

  private clear(): void {
    this.lastEvents.set([]);
    this.state.set(null);
    this.hud.set(null);
    this.error.set(null);
  }

  /** The seed is sent as a number or not at all (never NaN, null or ''). */
  private withValidSeed(request: StartGameRequest): StartGameRequest {
    const { seed, ...rest } = request;
    return typeof seed === 'number' && Number.isFinite(seed) ? { ...rest, seed } : rest;
  }
}
