import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GameState } from '../../models';
import { GameStore } from '../../services/game.store';
import { GameBoardComponent } from './game-board.component';

const game: GameState = {
  gameId: 'game-1',
  status: 'IN_PROGRESS',
  playerName: 'Player',
  levelId: 'easy',
  turn: 0,
  width: 4,
  height: 3,
  grid: ['####', '#S.#', '#E.#'],
  hero: { x: 1, y: 1 },
  lives: 3,
  enemies: [{ x: 2, y: 1 }],
  gems: [{ x: 2, y: 1 }, { x: 2, y: 2 }],
  gemsCollected: 0,
  score: null,
};

const sprites = (cell: Element) =>
  Array.from(cell.querySelectorAll('img.sprite'), (img) => img.getAttribute('src'));

describe('GameBoardComponent', () => {
  let state: ReturnType<typeof signal<GameState | null>>;
  let fixture: ComponentFixture<GameBoardComponent>;

  beforeEach(() => {
    state = signal<GameState | null>(game);
    TestBed.configureTestingModule({
      imports: [GameBoardComponent],
      providers: [{ provide: GameStore, useValue: { state } }],
    });
    fixture = TestBed.createComponent(GameBoardComponent);
    fixture.detectChanges();
  });

  it('draws the server grid and layers an enemy over a gem', () => {
    const heroCell = fixture.nativeElement.querySelector('[data-testid="cell-1-1"]');
    const enemyCell = fixture.nativeElement.querySelector('[data-testid="cell-2-1"]');
    const gemCell = fixture.nativeElement.querySelector('[data-testid="cell-2-2"]');

    expect(heroCell.getAttribute('aria-label')).toBe('entrance, hero');
    expect(enemyCell.getAttribute('aria-label')).toBe('floor, enemy over gem');
    expect(sprites(heroCell)).toEqual(['sprites/hero.svg']);
    expect(sprites(enemyCell)).toEqual(['sprites/gem.svg', 'sprites/enemy.svg']);
    expect(sprites(gemCell)).toEqual(['sprites/gem.svg']);
    expect(fixture.nativeElement.querySelectorAll('[role="gridcell"]').length).toBe(12);
  });

  it('forwards keyboard directions and prevents arrow-key scrolling', () => {
    const moves: string[] = [];
    fixture.componentInstance.moveRequested.subscribe((direction) => moves.push(direction));
    const arrow = new KeyboardEvent('keydown', { key: 'ArrowUp', cancelable: true });

    window.dispatchEvent(arrow);
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'd' }));

    expect(arrow.defaultPrevented).toBe(true);
    expect(moves).toEqual(['UP', 'RIGHT']);
  });

  it('ignores movement keys after the game ends', () => {
    state.set({ ...game, status: 'WON' });
    fixture.detectChanges();
    const moves: string[] = [];
    fixture.componentInstance.moveRequested.subscribe((direction) => moves.push(direction));

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowDown', cancelable: true }));

    expect(moves).toEqual([]);
  });
});
