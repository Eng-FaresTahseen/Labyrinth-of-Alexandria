/*
 * StartScreenComponent (VIEW)
 * Lists the mazes and levels the SERVER offers (so a fourth level appears with no client change),
 * takes a player name and an optional seed, and starts a game.
 * Reads: GameApiService (catalogue only), GameStore.busy and GameStore.error.
 * Forwards user actions: Start -> GameStore.start, then opens /game/:id.
 */
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { Level, MazeSummary, StartGameRequest } from '../../models';
import { GameApiService } from '../../services/game-api.service';
import { GameStore } from '../../services/game.store';

@Component({
  selector: 'app-start-screen',
  templateUrl: './start-screen.component.html',
  styleUrl: './start-screen.component.css',
})
export class StartScreenComponent implements OnInit {
  private readonly api = inject(GameApiService);
  private readonly router = inject(Router);
  protected readonly store = inject(GameStore);

  protected readonly mazes = signal<MazeSummary[]>([]);
  protected readonly levels = signal<Level[]>([]);
  protected readonly loading = signal(true);
  protected readonly loadError = signal<string | null>(null);
  protected readonly formError = signal<string | null>(null);

  protected readonly playerName = signal('Player');
  protected readonly mazeId = signal('');
  protected readonly levelId = signal('');
  protected readonly seedText = signal('');

  protected readonly canStart = computed(
    () => !this.loading() && !this.store.busy() && this.mazeId() !== '' && this.levelId() !== '',
  );

  async ngOnInit(): Promise<void> {
    try {
      const [mazes, levels] = await Promise.all([
        firstValueFrom(this.api.getMazes()),
        firstValueFrom(this.api.getLevels()),
      ]);
      this.mazes.set(mazes);
      this.levels.set(levels);
      this.mazeId.set(mazes[0]?.id ?? '');
      this.levelId.set(levels[0]?.id ?? '');
    } catch (e) {
      const message = (e as { message?: unknown } | null)?.message;
      this.loadError.set(typeof message === 'string' ? message : 'Cannot load mazes and levels.');
    } finally {
      this.loading.set(false);
    }
  }

  protected onName(event: Event): void {
    this.playerName.set((event.target as HTMLInputElement).value);
  }

  protected onMaze(event: Event): void {
    this.mazeId.set((event.target as HTMLSelectElement).value);
  }

  protected onLevel(event: Event): void {
    this.levelId.set((event.target as HTMLSelectElement).value);
  }

  protected onSeed(event: Event): void {
    this.seedText.set((event.target as HTMLInputElement).value);
  }

  protected async start(): Promise<void> {
    this.formError.set(null);
    const request: StartGameRequest = {
      playerName: this.playerName().trim() || 'Player',
      mazeId: this.mazeId(),
      levelId: this.levelId(),
    };
    const seedText = this.seedText().trim();
    if (seedText !== '') {
      const seed = Number(seedText);
      if (!Number.isInteger(seed)) {
        this.formError.set('The seed must be a whole number (or empty).');
        return;
      }
      request.seed = seed;
    }
    const id = await this.store.start(request);
    if (id !== null) {
      await this.router.navigate(['/game', id]);
    }
  }
}
