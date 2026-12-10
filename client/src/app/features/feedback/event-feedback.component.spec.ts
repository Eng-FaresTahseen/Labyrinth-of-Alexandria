import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { GameEvent } from '../../models';
import { GameStore } from '../../services/game.store';
import { describeEvent, EventFeedbackComponent } from './event-feedback.component';

const p = { gameId: 'g', turn: 1 };

describe('describeEvent', () => {
  it('has no message for plain moves and turn ends', () => {
    expect(describeEvent({ type: 'HeroMoved', payload: { ...p, from: { x: 0, y: 0 }, to: { x: 1, y: 0 } } })).toBeNull();
    expect(describeEvent({ type: 'TurnCompleted', payload: p })).toBeNull();
  });

  it('names the cause of a lost life', () => {
    const enemy = describeEvent({ type: 'LifeLost', payload: { ...p, cause: 'ENEMY', livesLeft: 2, respawnAt: { x: 0, y: 0 } } });
    const well = describeEvent({ type: 'LifeLost', payload: { ...p, cause: 'WELL', livesLeft: 1, respawnAt: { x: 0, y: 0 } } });
    expect(enemy?.text).toContain('enemy');
    expect(enemy?.kind).toBe('danger');
    expect(well?.text).toContain('well');
  });

  it('describes gems, loopholes and the end of the game', () => {
    expect(describeEvent({ type: 'GemCollected', payload: { ...p, lives: 4, gemsCollected: 1 } })?.kind).toBe('good');
    expect(describeEvent({ type: 'GemSpawned', payload: { ...p, at: { x: 1, y: 1 } } })?.kind).toBe('info');
    expect(describeEvent({ type: 'TeleportedThroughLoophole', payload: { ...p, from: { x: 1, y: 1 }, to: { x: 2, y: 2 } } })?.text).toContain('loophole');
    const score = { gemsCollected: 0, turnsTaken: 1, livesRemaining: 3, elapsedSeconds: 1 };
    expect(describeEvent({ type: 'GameEnded', payload: { ...p, status: 'WON', score } })?.kind).toBe('good');
    expect(describeEvent({ type: 'GameEnded', payload: { ...p, status: 'LOST', score } })?.kind).toBe('danger');
  });
});

describe('EventFeedbackComponent', () => {
  const lastEvents = signal<GameEvent[]>([]);

  beforeEach(() => {
    lastEvents.set([]);
    TestBed.configureTestingModule({
      imports: [EventFeedbackComponent],
      providers: [{ provide: GameStore, useValue: { lastEvents } }],
    });
  });

  it('shows a quiet text when nothing happened', () => {
    const f = TestBed.createComponent(EventFeedbackComponent);
    f.detectChanges();
    expect(f.nativeElement.textContent).toContain('Nothing special');
  });

  it('shows one message per notable event of the last turn', () => {
    lastEvents.set([
      { type: 'HeroMoved', payload: { ...p, from: { x: 0, y: 0 }, to: { x: 1, y: 0 } } },
      { type: 'LifeLost', payload: { ...p, cause: 'ENEMY', livesLeft: 2, respawnAt: { x: 0, y: 0 } } },
      { type: 'TurnCompleted', payload: p },
    ]);
    const f = TestBed.createComponent(EventFeedbackComponent);
    f.detectChanges();
    const messages = f.nativeElement.querySelectorAll('[data-testid="message"]');
    expect(messages.length).toBe(1);
    expect(messages[0].textContent).toContain('enemy');
  });
});
