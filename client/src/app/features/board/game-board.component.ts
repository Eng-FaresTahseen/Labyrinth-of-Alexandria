/*
 * GameBoardComponent (VIEW)
 * Shows the server-provided maze and its occupants as sprites, reads GameStore.state,
 * and forwards keyboard directions through moveRequested.
 * Cells keep a readable size; a maze bigger than the screen scrolls, and the view
 * follows the hero after every move (like a camera).
 */
import {
  Component,
  ElementRef,
  HostListener,
  Injector,
  afterNextRender,
  computed,
  effect,
  inject,
  output,
  viewChild,
} from '@angular/core';
import { Direction } from '../../models';
import { GameStore } from '../../services/game.store';

type Sprite = 'hero' | 'enemy' | 'gem';

interface BoardCell {
  terrain: string;
  /** Drawn bottom to top: an enemy standing on a gem is ['gem', 'enemy']. */
  sprites: Sprite[];
  description: string;
}

@Component({
  selector: 'app-game-board',
  templateUrl: './game-board.component.html',
  styleUrl: './game-board.component.css',
})
export class GameBoardComponent {
  private readonly store = inject(GameStore);
  private readonly injector = inject(Injector);
  private readonly viewport = viewChild<ElementRef<HTMLElement>>('viewport');

  readonly state = this.store.state;
  readonly moveRequested = output<Direction>();
  readonly board = computed(() => {
    const state = this.state();
    if (state === null) return [];

    return state.grid.map((row, y) =>
      Array.from(row, (terrain, x): BoardCell => {
        const isHero = state.hero.x === x && state.hero.y === y;
        const isEnemy = state.enemies.some((position) => position.x === x && position.y === y);
        const isGem = state.gems.some((position) => position.x === x && position.y === y);
        const sprites: Sprite[] = isHero
          ? ['hero']
          : [...(isGem ? (['gem'] as const) : []), ...(isEnemy ? (['enemy'] as const) : [])];
        const occupant = isHero
          ? 'hero'
          : isEnemy && isGem
            ? 'enemy over gem'
            : isEnemy
              ? 'enemy'
              : isGem
                ? 'gem'
                : '';

        return {
          terrain,
          sprites,
          description: `${this.terrainName(terrain)}${occupant ? `, ${occupant}` : ''}`,
        };
      }),
    );
  });

  constructor() {
    // Every time the server moves the hero, wait for the DOM to update, then centre the view on him.
    effect(() => {
      const hero = this.state()?.hero;
      if (!hero) return;
      afterNextRender(() => this.centreOn(hero.x, hero.y), { injector: this.injector });
    });
  }

  @HostListener('window:keydown', ['$event'])
  onKeydown(event: KeyboardEvent): void {
    const direction = this.directionForKey(event.key);
    if (direction === null) return;

    if (event.key.startsWith('Arrow')) event.preventDefault();

    const state = this.state();
    if (state === null || state.status !== 'IN_PROGRESS') return;

    this.moveRequested.emit(direction);
  }

  /** Scrolls only the board's own viewport (never the whole page). Smoothness comes from CSS. */
  private centreOn(x: number, y: number): void {
    const viewport = this.viewport()?.nativeElement;
    const cell = viewport?.querySelector<HTMLElement>(`[data-testid="cell-${x}-${y}"]`);
    if (!viewport || !cell) return;

    viewport.scrollLeft = cell.offsetLeft - (viewport.clientWidth - cell.offsetWidth) / 2;
    viewport.scrollTop = cell.offsetTop - (viewport.clientHeight - cell.offsetHeight) / 2;
  }

  private directionForKey(key: string): Direction | null {
    switch (key.toLowerCase()) {
      case 'arrowup':
      case 'w':
        return 'UP';
      case 'arrowdown':
      case 's':
        return 'DOWN';
      case 'arrowleft':
      case 'a':
        return 'LEFT';
      case 'arrowright':
      case 'd':
        return 'RIGHT';
      default:
        return null;
    }
  }

  private terrainName(terrain: string): string {
    switch (terrain) {
      case '#':
        return 'wall';
      case '.':
        return 'floor';
      case 'S':
        return 'entrance';
      case 'E':
        return 'exit';
      case 'O':
        return 'well';
      case 'L':
        return 'loophole';
      default:
        return 'unknown cell';
    }
  }
}
