import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { HudComponent } from './hud.component';
import { GameStore } from '../../services/game.store';
import { GameEvent, Hud } from '../../models';

const hud0: Hud = {
  lives: 3, x: 1, y: 1, turn: 0, bearingDegrees: 90, compass8: 'E', gemsCollected: 0, levelId: 'easy',
};

describe('HudComponent', () => {
  const hud = signal<Hud | null>(null);
  const lastEvents = signal<GameEvent[]>([]);

  beforeEach(() => {
    hud.set(null);
    lastEvents.set([]);
    TestBed.configureTestingModule({
      imports: [HudComponent],
      providers: [{ provide: GameStore, useValue: { hud, lastEvents } }],
    });
  });

  function text(f: { nativeElement: HTMLElement }, id: string): string {
    return f.nativeElement.querySelector(`[data-testid="${id}"]`)?.textContent?.trim() ?? '';
  }

  it('shows a placeholder without a game', () => {
    const f = TestBed.createComponent(HudComponent);
    f.detectChanges();
    expect(f.nativeElement.textContent).toContain('No game');
  });

  it('shows the HUD after a reload (no events) and rotates the arrow', () => {
    hud.set(hud0);
    const f = TestBed.createComponent(HudComponent);
    f.detectChanges();
    expect(text(f, 'lives')).toBe('3');
    expect(text(f, 'position')).toBe('(1, 1)');
    expect(text(f, 'level')).toBe('easy');
    expect(text(f, 'compass8')).toBe('E');
    const arrow = f.nativeElement.querySelector('[data-testid="arrow"]') as SVGElement;
    expect(arrow.style.transform).toBe('rotate(90deg)');
  });

  it('updates from the events of a move answer', () => {
    hud.set(hud0);
    const f = TestBed.createComponent(HudComponent);
    f.detectChanges();

    const events: GameEvent[] = [
      { type: 'HeroMoved', payload: { gameId: 'g', turn: 1, from: { x: 1, y: 1 }, to: { x: 2, y: 1 } } },
      { type: 'TurnCompleted', payload: { gameId: 'g', turn: 1 } },
    ];
    hud.set({ ...hud0, x: 2, turn: 1, bearingDegrees: 45, compass8: 'NE' });
    lastEvents.set(events);
    f.detectChanges();

    expect(text(f, 'position')).toBe('(2, 1)');
    expect(text(f, 'turn')).toBe('1');
    expect(text(f, 'compass8')).toBe('NE');
    const arrow = f.nativeElement.querySelector('[data-testid="arrow"]') as SVGElement;
    expect(arrow.style.transform).toBe('rotate(45deg)');
  });

  it('shows the server HUD when the reducer disagrees', () => {
    hud.set(hud0);
    const f = TestBed.createComponent(HudComponent);
    f.detectChanges();
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);

    // events say lives 1, server says lives 3
    lastEvents.set([
      { type: 'GemCollected', payload: { gameId: 'g', turn: 1, lives: 1, gemsCollected: 1 } },
    ]);
    hud.set({ ...hud0, turn: 1, lives: 3 });
    f.detectChanges();
    expect(text(f, 'lives')).toBe('3');
  });
});
