/*
 * StartOptionsService (controller for the start screen, no state of the game)
 * Loads GET /mazes and GET /levels once and keeps the answer, so coming back to the start
 * screen ("Change level") does not repeat the requests. A failed load is not kept: the next
 * call asks the server again (this is what the "Try again" button uses).
 * HTTP goes through GameApiService only; this class never touches HttpClient.
 */
import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, shareReplay, tap } from 'rxjs';
import { GameApiService } from '../../services/game-api.service';
import { Level, MazeSummary } from '../../models';

export interface StartOptions {
  mazes: MazeSummary[];
  levels: Level[];
}

@Injectable({ providedIn: 'root' })
export class StartOptionsService {
  private readonly api = inject(GameApiService);
  private cached: Observable<StartOptions> | null = null;

  load(): Observable<StartOptions> {
    if (this.cached === null) {
      this.cached = forkJoin({
        mazes: this.api.getMazes(),
        levels: this.api.getLevels(),
      }).pipe(
        // forkJoin completes after one answer; shareReplay hands the same answer to later callers.
        shareReplay({ bufferSize: 1, refCount: false }),
        // On error forget the cache so a retry asks the server again.
        tap({ error: () => (this.cached = null) }),
      );
    }
    return this.cached;
  }
}
