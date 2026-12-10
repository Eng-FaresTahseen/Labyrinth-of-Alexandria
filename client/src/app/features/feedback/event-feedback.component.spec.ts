import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { GameEvent } from '../../models';
import { GameStore } from '../../services/game.store';
import { EventFeedbackComponent } from './event-feedback.component';

const base = { gameId: 'g', turn: 1 };
const at = { x: 1, y: 1 };

describe('EventFeedbackComponent', () => {
  const lastEvents = signal<GameEvent[]>([]);

  beforeEach(() => {
    lastEvents.set([]);
    TestBed.configureTestingModule({
      imports: [EventFeedbackComponent],
      providers: [{ provide: GameStore, useValue: { lastEvents } }],
    });
  });

  function render(events: GameEvent[]): HTMLElement[] {
    lastEvents.set(events);
    const f = TestBed.createComponent(EventFeedbackComponent);
    f.detectChanges();
    return Array.from((f.nativeElement as HTMLElement).querySelectorAll<HTMLElement>('li'));
  }

  it('shows nothing and has a polite live region when there are no events', () => {
    const f = TestBed.createComponent(EventFeedbackComponent);
    f.detectChanges();
    expect(f.nativeElement.querySelectorAll('li').length).toBe(0);
    expect(f.nativeElement.querySelector('[aria-live="polite"]')).not.toBeNull();
  });

  it('shows the enemy message with a shake', () => {
    const [li] = render([
      { type: 'LifeLost', payload: { ...base, cause: 'ENEMY', livesLeft: 2, respawnAt: at } },
    ]);
    expect(li.textContent?.trim()).toBe('An enemy hit you!');
    expect(li.classList.contains('shake')).toBe(true);
  });

  it('shows the well message with a shake', () => {
    const [li] = render([
      { type: 'LifeLost', payload: { ...base, cause: 'WELL', livesLeft: 2, respawnAt: at } },
    ]);
    expect(li.textContent?.trim()).toBe('You fell into a well.');
    expect(li.classList.contains('shake')).toBe(true);
  });

  it('shows the loophole message with a flash', () => {
    const [li] = render([
      { type: 'TeleportedThroughLoophole', payload: { ...base, from: at, to: { x: 3, y: 3 } } },
    ]);
    expect(li.textContent?.trim()).toBe('You went through a loophole.');
    expect(li.classList.contains('flash')).toBe(true);
    expect(li.classList.contains('shake')).toBe(false);
  });

  it('shows gem messages without animation, in event order, skipping routine events', () => {
    const items = render([
      { type: 'HeroMoved', payload: { ...base, from: at, to: at } },
      { type: 'GemCollected', payload: { ...base, lives: 3, gemsCollected: 1 } },
      { type: 'GemSpawned', payload: { ...base, at } },
      { type: 'TurnCompleted', payload: base },
    ]);
    expect(items.map((li) => li.textContent?.trim())).toEqual([
      'Gem collected.',
      'A new gem appeared.',
    ]);
    expect(
      items.every((li) => !li.classList.contains('shake') && !li.classList.contains('flash')),
    ).toBe(true);
  });

  it('shows at most the latest 5 messages and replaces them on the next answer', () => {
    const gem: GameEvent = { type: 'GemSpawned', payload: { ...base, at } };
    const f = TestBed.createComponent(EventFeedbackComponent);
    lastEvents.set(Array.from({ length: 8 }, () => gem));
    f.detectChanges();
    expect(f.nativeElement.querySelectorAll('li').length).toBe(5);

    lastEvents.set([
      { type: 'GemCollected', payload: { ...base, turn: 2, lives: 3, gemsCollected: 1 } },
    ]);
    f.detectChanges();
    const lis = f.nativeElement.querySelectorAll('li');
    expect(lis.length).toBe(1);
    expect(lis[0].textContent.trim()).toBe('Gem collected.');
  });
});
