/*
 * GameBoardComponent (VIEW)
 * Shows the server-provided maze and its occupants as sprites, reads GameStore.state,
 * and forwards keyboard directions through moveRequested.
 * Camera: only a window of VIEW_COLS x VIEW_ROWS cells is shown, centred on the hero
 * (clamped at the maze edges). There is no scrollbar, so the rest of the maze is hidden
 * and the player has to rely on the HUD compass to find the exit.
 */
import { Component, HostListener, computed, inject, output } from '@angular/core';
import { Direction } from '../../models';
import { GameStore } from '../../services/game.store';

type Sprite = 'hero' | 'enemy' | 'gem';

/** Size of the camera window in cells (odd numbers keep the hero in the exact centre). */
const VIEW_COLS = 11;
const VIEW_ROWS = 9;

interface Camera {
  cols: number;
  rows: number;
  /** Top-left cell of the window. */
  x: number;
  y: number;
}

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

  /** The window of the maze that is visible, following the hero. */
  readonly camera = computed((): Camera | null => {
    const state = this.state();
    if (state === null) return null;

    const cols = Math.min(VIEW_COLS, state.width);
    const rows = Math.min(VIEW_ROWS, state.height);
    return {
      cols,
      rows,
      x: this.clamp(state.hero.x - Math.floor(cols / 2), 0, state.width - cols),
      y: this.clamp(state.hero.y - Math.floor(rows / 2), 0, state.height - rows),
    };
  });

  @HostListener('window:keydown', ['$event'])
  onKeydown(event: KeyboardEvent): void {
    const direction = this.directionForKey(event.key);
    if (direction === null) return;

    if (event.key.startsWith('Arrow')) event.preventDefault();

    const state = this.state();
    if (state === null || state.status !== 'IN_PROGRESS') return;

    this.moveRequested.emit(direction);
  }

  private clamp(value: number, min: number, max: number): number {
    return Math.max(min, Math.min(max, value));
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
