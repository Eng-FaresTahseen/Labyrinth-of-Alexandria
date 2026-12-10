import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { GameStore } from '../../services/game.store';
import { GameControlsComponent } from './game-controls.component';

describe('GameControlsComponent', () => {
  const busy = signal(false);
  const store = {
    busy,
    move: vi.fn(() => Promise.resolve()),
    restart: vi.fn(() => Promise.resolve()),
    newGame: vi.fn(() => Promise.resolve()),
  };
  const router = { navigate: vi.fn(() => Promise.resolve(true)) };

  beforeEach(() => {
    busy.set(false);
    store.move.mockClear();
    store.restart.mockClear();
    store.newGame.mockClear();
    router.navigate.mockClear();
    TestBed.configureTestingModule({
      imports: [GameControlsComponent],
      providers: [
        { provide: GameStore, useValue: store },
        { provide: Router, useValue: router },
      ],
    });
  });

  const render = () => {
    const f = TestBed.createComponent(GameControlsComponent);
    f.detectChanges();
    return f.nativeElement as HTMLElement;
  };

  it('sends the pressed direction to the store and decides nothing itself', () => {
    const el = render();
    (el.querySelector('button.up') as HTMLButtonElement).click();
    (el.querySelector('button.left') as HTMLButtonElement).click();
    expect(store.move).toHaveBeenNthCalledWith(1, 'UP');
    expect(store.move).toHaveBeenNthCalledWith(2, 'LEFT');
  });

  it('restarts the current game through the store', () => {
    const el = render();
    (el.querySelector('[data-testid="restart"]') as HTMLButtonElement).click();
    expect(store.restart).toHaveBeenCalledTimes(1);
  });

  it('"Change level" deletes the game and goes back to the start screen', async () => {
    const el = render();
    (el.querySelector('[data-testid="change-level"]') as HTMLButtonElement).click();
    await Promise.resolve();
    await Promise.resolve();
    expect(store.newGame).toHaveBeenCalledTimes(1);
    expect(router.navigate).toHaveBeenCalledWith(['/']);
  });

  it('disables the pad and restart while a request is running', () => {
    busy.set(true);
    const el = render();
    expect((el.querySelector('button.up') as HTMLButtonElement).disabled).toBe(true);
    expect((el.querySelector('[data-testid="restart"]') as HTMLButtonElement).disabled).toBe(true);
  });
});
