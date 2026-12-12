import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { GameState } from '../../models';
import { GameStore } from '../../services/game.store';
import { GameOverComponent } from './game-over.component';

const game = (over: Partial<GameState>): GameState => ({
  gameId: 'g1', status: 'IN_PROGRESS', playerName: 'p', levelId: 'easy', turn: 5, width: 3, height: 3,
  grid: ['###', 'S.E', '###'], hero: { x: 2, y: 1 }, lives: 3, enemies: [], gems: [], gemsCollected: 1,
  score: null, ...over,
});

describe('GameOverComponent', () => {
  const state = signal<GameState | null>(null);
  const store = { state, busy: signal(false), restart: vi.fn(), newGame: vi.fn(() => Promise.resolve()) };

  beforeEach(() => {
    state.set(null);
    store.restart.mockClear();
    store.newGame.mockClear();
    TestBed.configureTestingModule({ imports: [GameOverComponent], providers: [{ provide: GameStore, useValue: store }] });
  });

  const query = (f: { nativeElement: HTMLElement }, id: string) => f.nativeElement.querySelector(`[data-testid="${id}"]`);

  it('is hidden while the game is in progress', () => {
    state.set(game({}));
    const f = TestBed.createComponent(GameOverComponent);
    f.detectChanges();
    expect(query(f, 'game-over')).toBeNull();
  });

  it('shows the result and the SERVER score when the status is WON', () => {
    state.set(game({ status: 'WON', score: { gemsCollected: 1, turnsTaken: 5, livesRemaining: 3, elapsedSeconds: 9 } }));
    const f = TestBed.createComponent(GameOverComponent);
    f.detectChanges();
    expect(query(f, 'result')?.textContent).toContain('escaped');
    expect(query(f, 'score-turns')?.textContent?.trim()).toBe('5');
    expect(query(f, 'score-time')?.textContent).toContain('9');
  });

  it('shows the lost message when the status is LOST', () => {
    state.set(game({ status: 'LOST', lives: 0, score: { gemsCollected: 0, turnsTaken: 3, livesRemaining: 0, elapsedSeconds: 1 } }));
    const f = TestBed.createComponent(GameOverComponent);
    f.detectChanges();
    expect(query(f, 'result')?.textContent).toContain('lost');
  });

  it('Play again restarts, New game clears the game and goes to the start screen', async () => {
    state.set(game({ status: 'LOST', score: { gemsCollected: 0, turnsTaken: 3, livesRemaining: 0, elapsedSeconds: 1 } }));
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const f = TestBed.createComponent(GameOverComponent);
    f.detectChanges();
    (query(f, 'play-again') as HTMLButtonElement).click();
    expect(store.restart).toHaveBeenCalled();
    (query(f, 'new-game') as HTMLButtonElement).click();
    await new Promise((resolve) => setTimeout(resolve));
    expect(store.newGame).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith(['/']);
  });
});
