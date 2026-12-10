/*
 * GameBoardComponent (VIEW)
 * Shows the server-provided maze and its occupants, reads GameStore.state,
 * and forwards keyboard directions through moveRequested.
 */
import { Component, HostListener, computed, inject, output } from '@angular/core';
import { Direction } from '../../models';
import { GameStore } from '../../services/game.store';

interface BoardCell {
  terrain: string;
  marker: string;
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
        const marker = isHero ? 'H' : isEnemy ? 'X' : isGem ? '◆' : '';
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
          marker,
          description: `${this.terrainName(terrain)}${occupant ? `, ${occupant}` : ''}`,
        };
      }),
    );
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
