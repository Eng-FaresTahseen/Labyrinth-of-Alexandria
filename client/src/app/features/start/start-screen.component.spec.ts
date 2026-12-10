import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { GameApiService } from '../../services/game-api.service';
import { GameStore } from '../../services/game.store';
import { StartScreenComponent } from './start-screen.component';

const mazes = [{ id: 'm1', name: 'Upper Gallery', width: 12, height: 10 }];
const levels = [
  { id: 'easy', displayName: 'Easy', enemyCount: 2 },
  { id: 'insane', displayName: 'Insane', enemyCount: 9 },
];

async function settle(f: { detectChanges(): void }): Promise<void> {
  await new Promise((resolve) => setTimeout(resolve));
  f.detectChanges();
}

describe('StartScreenComponent', () => {
  const store = { busy: signal(false), error: signal<string | null>(null), start: vi.fn((_request: unknown) => Promise.resolve<string | null>('g1')) };
  const api = { getMazes: vi.fn(() => of(mazes)), getLevels: vi.fn(() => of(levels)) };

  beforeEach(() => {
    store.start.mockClear();
    api.getMazes.mockReturnValue(of(mazes));
    api.getLevels.mockReturnValue(of(levels));
    TestBed.configureTestingModule({
      imports: [StartScreenComponent],
      providers: [{ provide: GameApiService, useValue: api }, { provide: GameStore, useValue: store }],
    });
  });

  it('builds the level list from the server answer, so a new level needs no client change', async () => {
    const f = TestBed.createComponent(StartScreenComponent);
    f.detectChanges();
    await settle(f);
    const options = Array.from<HTMLOptionElement>(f.nativeElement.querySelectorAll('[data-testid="level"] option'));
    expect(options.map((o) => o.textContent?.trim())).toEqual(['Easy (2 enemies)', 'Insane (9 enemies)']);
  });

  it('starts a game with the selected values and opens /game/:id', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const f = TestBed.createComponent(StartScreenComponent);
    f.detectChanges();
    await settle(f);
    (f.nativeElement.querySelector('[data-testid="seed"]') as HTMLInputElement).value = '5';
    f.nativeElement.querySelector('[data-testid="seed"]').dispatchEvent(new Event('input'));
    (f.nativeElement.querySelector('[data-testid="start"]') as HTMLButtonElement).click();
    await settle(f);
    expect(store.start).toHaveBeenCalledWith({ playerName: 'Player', mazeId: 'm1', levelId: 'easy', seed: 5 });
    expect(navigate).toHaveBeenCalledWith(['/game', 'g1']);
  });

  it('refuses a seed that is not a whole number and does not call the server', async () => {
    const f = TestBed.createComponent(StartScreenComponent);
    f.detectChanges();
    await settle(f);
    (f.nativeElement.querySelector('[data-testid="seed"]') as HTMLInputElement).value = 'abc';
    f.nativeElement.querySelector('[data-testid="seed"]').dispatchEvent(new Event('input'));
    (f.nativeElement.querySelector('[data-testid="start"]') as HTMLButtonElement).click();
    await settle(f);
    expect(store.start).not.toHaveBeenCalled();
    expect(f.nativeElement.textContent).toContain('whole number');
  });

  it('shows the error when the catalogue cannot be loaded', async () => {
    api.getMazes.mockReturnValue(throwError(() => ({ status: 0, message: 'Cannot connect to the server.' })));
    const f = TestBed.createComponent(StartScreenComponent);
    f.detectChanges();
    await settle(f);
    expect(f.nativeElement.querySelector('[data-testid="load-error"]')?.textContent).toContain('Cannot connect');
  });
});
