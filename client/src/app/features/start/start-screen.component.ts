// StartScreenComponent (view). Shows: a "Press any key" gate, then name + seed fields, maze list, level list, Start button.
// Reads: GameStore.busy and GameStore.error (the store's own state), plus the answer of GameStore.start() to open /game/:id.
// Forwards: the chosen {playerName, mazeId, levelId, seed?} to GameStore.start(). It decides no game rule:
// whether the maze or level exist is answered by the server (404 / 400) and its message is shown as is.
// Mazes and levels come from StartOptionsService (GET /mazes + GET /levels, asked once and kept), so a new
// server-side level appears with no client change.
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { GameStore } from '../../services/game.store';
import { Level, MazeSummary, StartGameRequest } from '../../models';
import { StartOptionsService } from './start-options.service';

const INTEGER = /^-?\d+$/;

@Component({
  selector: 'app-start-screen',
  templateUrl: './start-screen.component.html',
  styleUrl: './start-screen.component.css',
  host: {
    '(window:keydown)': 'enter()',
    '(window:pointerdown)': 'enter()',
    '(window:keydown.escape)': 'showCredits.set(false)',
  },
})
export class StartScreenComponent {
  private readonly options = inject(StartOptionsService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly store = inject(GameStore);

  readonly name = signal('Player');
  readonly seedText = signal(''); // empty = no seed (left out of the request)
  readonly mazes = signal<MazeSummary[]>([]);
  readonly levels = signal<Level[]>([]);
  readonly mazeId = signal('');
  readonly levelId = signal('');
  readonly loading = signal(true);
  readonly entered = signal(false); // false while the "Press any key" gate is shown
  readonly loadError = signal<string | null>(null);
  readonly showCredits = signal(false); // true while the credits panel is open
  readonly starting = signal(false); // true while POST /games runs
  readonly startError = signal<string | null>(null);

  readonly credits: { title: string; lines: string[] }[] = [
    { title: 'Team', lines: ['Fares Tahseen', 'Abdelrahman Mohamed', 'Mohamed Hamed', 'Mohamed Saber', 'Youssef Mohamed'] },
  ];

  readonly seedValid = computed(() => {
    const text = this.seedText().trim();
    return text === '' || (INTEGER.test(text) && Number.isSafeInteger(Number(text)));
  });

  readonly canStart = computed(
    () =>
      !this.loading() &&
      !this.starting() &&
      !this.store.busy() &&
      !!this.name().trim() &&
      !!this.mazeId() &&
      !!this.levelId() &&
      this.seedValid(),
  );

  // Sounds. Files live in public/audio/. Volume is 0..1.
  // Short spoken title (about 4 s), played once.
  private readonly voice = this.sound('audio/labyrinth_of_alexandria.mp3', 0.4);
  // Played on the first key / click ("Press any key").
  private readonly rock = this.sound('audio/rock.mp3', 0.8);

  constructor() {
    this.loadOptions();

  }

  /** Asks the server for mazes and levels (the service keeps the answer; a failure is not kept). */
  loadOptions(): void {
    this.loading.set(true);
    this.loadError.set(null);
    this.options
      .load()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ mazes, levels }) => {
          this.mazes.set(mazes);
          this.levels.set(levels);
          this.mazeId.set(mazes[0]?.id ?? '');
          this.levelId.set(levels[0]?.id ?? '');
          this.loading.set(false);
        },
        error: (e: unknown) => {
          this.loadError.set(messageOf(e));
          this.loading.set(false);
        },
      });
  }

  start(): void {
    if (!this.canStart()) return;
    const seedText = this.seedText().trim();
    const request: StartGameRequest = {
      playerName: this.name().trim(),
      mazeId: this.mazeId(),
      levelId: this.levelId(),
      // a number or nothing: never null or ''
      ...(seedText === '' ? {} : { seed: Number(seedText) }),
    };
    this.starting.set(true);
    this.startError.set(null);
    this.store
      .start(request)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        // The game id lives in the URL: open /game/:id with the id the server gave.
        next: (game) => {
          this.starting.set(false);
          void this.router.navigate(['/game', game.gameId]);
        },
        error: (e: unknown) => {
          this.starting.set(false);
          this.startError.set(messageOf(e));
        },
      });
  }

  /** First key or click: lift the gate, play the rock hit and say the title.
   *  (The gesture is what lets the browser play audio.) */
  enter(): void {
    if (this.entered()) return;
    this.entered.set(true);
    this.play(this.rock);
    this.play(this.voice);
  }

  onName(event: Event): void {
    this.name.set((event.target as HTMLInputElement).value);
  }

  onSeed(event: Event): void {
    this.seedText.set((event.target as HTMLInputElement).value);
  }

  onMaze(event: Event): void {
    this.mazeId.set((event.target as HTMLSelectElement).value);
  }

  onLevel(event: Event): void {
    this.levelId.set((event.target as HTMLSelectElement).value);
  }

  private sound(src: string, volume: number, loop = false): HTMLAudioElement {
    const audio = new Audio(src);
    audio.volume = volume;
    audio.loop = loop;
    return audio;
  }

  /** Browsers may refuse to play (no gesture yet, file missing): that is fine, the game works without sound. */
  private play(audio: HTMLAudioElement): void {
    const result = audio.play() as Promise<void> | undefined;
    result?.catch(() => undefined);
  }
}

/** Pulls one readable string out of whatever the error interceptor or Angular threw. */
function messageOf(e: unknown): string {
  if (typeof e === 'string' && e.length > 0) return e;
  if (typeof e === 'object' && e !== null) {
    const body = (e as { error?: { message?: unknown } }).error?.message;
    if (typeof body === 'string' && body.length > 0) return body;
    const direct = (e as { message?: unknown }).message;
    if (typeof direct === 'string' && direct.length > 0) return direct;
  }
  return 'Could not reach the server.';
}
