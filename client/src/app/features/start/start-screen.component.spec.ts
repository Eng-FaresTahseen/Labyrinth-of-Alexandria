import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, Subject, of, throwError } from 'rxjs';
import { StartScreenComponent } from './start-screen.component';
import { StartOptions, StartOptionsService } from './start-options.service';
import { GameStore } from '../../services/game.store';
import { GameState, Level, MazeSummary, StartGameRequest } from '../../models';

const mazes: MazeSummary[] = [
  { id: 'catacomb-legacy', name: 'Catacomb Legacy', width: 10, height: 8 },
  { id: 'pharos', name: 'Pharos', width: 20, height: 12 },
];
const levels: Level[] = [
  { id: 'easy', displayName: 'Easy', enemyCount: 1 },
  { id: 'medium', displayName: 'Medium', enemyCount: 3 },
  { id: 'hard', displayName: 'Hard', enemyCount: 5 },
];

describe('StartScreenComponent', () => {
  const state = signal<GameState | null>(null);
  const error = signal<string | null>(null);
  const busy = signal(false);
  const load = vi.fn<() => Observable<StartOptions>>();
  const start = vi.fn<(request: StartGameRequest) => Observable<GameState>>();
  const navigate = vi.fn<(commands: unknown[]) => Promise<boolean>>();

  beforeEach(() => {
    // jsdom has no audio: play() and pause() are stubs so the sounds do nothing.
    vi.spyOn(HTMLMediaElement.prototype, 'play').mockResolvedValue(undefined);
    vi.spyOn(HTMLMediaElement.prototype, 'pause').mockImplementation(() => undefined);
  });
  afterEach(() => vi.restoreAllMocks());

  function setup(options: Observable<StartOptions> = of({ mazes, levels })): ComponentFixture<StartScreenComponent> {
    load.mockReset().mockReturnValue(options);
    start.mockReset().mockReturnValue(of({ gameId: 'g1' } as GameState));
    navigate.mockReset().mockResolvedValue(true);
    state.set(null);
    error.set(null);
    busy.set(false);
    TestBed.configureTestingModule({
      imports: [StartScreenComponent],
      providers: [
        { provide: StartOptionsService, useValue: { load } },
        { provide: GameStore, useValue: { state, error, busy, start } },
        { provide: Router, useValue: { navigate } },
      ],
    });
    const f = TestBed.createComponent(StartScreenComponent);
    f.detectChanges();
    return f;
  }

  function one<T extends HTMLElement>(f: ComponentFixture<StartScreenComponent>, id: string): T {
    return f.nativeElement.querySelector(`[data-testid="${id}"]`) as T;
  }
  function type(f: ComponentFixture<StartScreenComponent>, id: string, value: string): void {
    const input = one<HTMLInputElement>(f, id);
    input.value = value;
    input.dispatchEvent(new Event('input'));
    f.detectChanges();
  }
  function choose(f: ComponentFixture<StartScreenComponent>, id: string, value: string): void {
    const select = one<HTMLSelectElement>(f, id);
    select.value = value;
    select.dispatchEvent(new Event('change'));
    f.detectChanges();
  }
  const startButton = (f: ComponentFixture<StartScreenComponent>) => one<HTMLButtonElement>(f, 'start');
  const optionTexts = (f: ComponentFixture<StartScreenComponent>, id: string) =>
    Array.from(one<HTMLSelectElement>(f, id).options).map((o) => o.textContent?.replace(/\s+/g, ' ').trim());

  it('lists the mazes with their size and the levels with their enemy count', () => {
    const f = setup();
    expect(optionTexts(f, 'maze')).toEqual(['Catacomb Legacy (10×8)', 'Pharos (20×12)']);
    expect(optionTexts(f, 'level')).toEqual(['Easy · 1 enemy', 'Medium · 3 enemies', 'Hard · 5 enemies']);
  });

  it('builds the level list from the answer, so a fourth level needs no client change', () => {
    const fourth: Level = { id: 'nightmare', displayName: 'Nightmare', enemyCount: 9 };
    const f = setup(of({ mazes, levels: [...levels, fourth] }));
    expect(optionTexts(f, 'level').length).toBe(4);
    expect(optionTexts(f, 'level')[3]).toBe('Nightmare · 9 enemies');
  });

  it('asks for mazes and levels once, not on key presses', () => {
    const f = setup();
    type(f, 'name', 'A');
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'a' }));
    expect(load).toHaveBeenCalledTimes(1);
  });

  it('keeps Start disabled while the request runs', () => {
    const f = setup();
    start.mockReturnValue(new Subject<GameState>());
    startButton(f).click();
    f.detectChanges();
    expect(startButton(f).disabled).toBe(true);
  });

  it('shows the "Press any key" gate until the first key or click', () => {
    const f = setup();
    expect(one(f, 'gate').classList.contains('gone')).toBe(false);
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'x' }));
    f.detectChanges();
    expect(one(f, 'gate').classList.contains('gone')).toBe(true);
    expect(f.nativeElement.querySelector('.panel')?.classList.contains('shown')).toBe(true);
  });

  it('keeps Start disabled while the lists load', () => {
    const pending = new Subject<StartOptions>();
    const f = setup(pending);
    expect(startButton(f).disabled).toBe(true);
    pending.next({ mazes, levels });
    pending.complete();
    f.detectChanges();
    expect(startButton(f).disabled).toBe(false);
  });

  it('sends the default name, the first maze and level, and no seed', () => {
    const f = setup();
    startButton(f).click();
    const request = start.mock.calls[0][0];
    expect(request).toEqual({ playerName: 'Player', mazeId: 'catacomb-legacy', levelId: 'easy' });
    expect('seed' in request).toBe(false);
  });

  it('sends the picked maze and level, the trimmed name and the seed as a number', () => {
    const f = setup();
    choose(f, 'maze', 'pharos');
    choose(f, 'level', 'hard');
    type(f, 'name', '  Hypatia ');
    type(f, 'seed', '42');
    startButton(f).click();
    expect(start.mock.calls[0][0]).toEqual({
      playerName: 'Hypatia',
      mazeId: 'pharos',
      levelId: 'hard',
      seed: 42,
    });
  });

  it('opens /game/:id with the id the server answered', () => {
    const f = setup();
    startButton(f).click();
    f.detectChanges();
    expect(navigate).toHaveBeenCalledWith(['/game', 'g1']);
  });

  it('disables Start for an empty name, a busy store, or a seed that is not a whole number', () => {
    const f = setup();
    type(f, 'name', '   ');
    expect(startButton(f).disabled).toBe(true);
    type(f, 'name', 'Ana');
    expect(startButton(f).disabled).toBe(false);

    type(f, 'seed', 'abc');
    expect(startButton(f).disabled).toBe(true);
    expect(one(f, 'seed-note')).toBeTruthy();
    type(f, 'seed', '1.5');
    expect(startButton(f).disabled).toBe(true);
    type(f, 'seed', '');
    expect(startButton(f).disabled).toBe(false);

    busy.set(true);
    f.detectChanges();
    expect(startButton(f).disabled).toBe(true);
  });

  it("shows the server's message when it refuses the start, and does not navigate", () => {
    const f = setup();
    start.mockReturnValue(throwError(() => ({ message: 'Unknown maze: nope' })));
    startButton(f).click();
    f.detectChanges();
    expect(navigate).not.toHaveBeenCalled();
    expect(startButton(f).disabled).toBe(false);
    expect(one(f, 'message').textContent).toContain('Unknown maze: nope');
  });

  it('shows a load failure with a Try again button that asks the server again', () => {
    const f = setup(throwError(() => ({ message: 'Server unavailable' })));
    expect(one(f, 'message').textContent).toContain('Server unavailable');
    expect(startButton(f).disabled).toBe(true);

    load.mockReturnValue(of({ mazes, levels }));
    one<HTMLButtonElement>(f, 'retry').click();
    f.detectChanges();
    expect(load).toHaveBeenCalledTimes(2);
    expect(optionTexts(f, 'maze').length).toBe(2);
    expect(startButton(f).disabled).toBe(false);
  });

  it('opens and closes the credits panel', () => {
    const f = setup();
    expect(one(f, 'credits')).toBeNull();
    one<HTMLButtonElement>(f, 'credits-open').click();
    f.detectChanges();
    expect(one(f, 'credits')).toBeTruthy();
    one<HTMLButtonElement>(f, 'credits-close').click();
    f.detectChanges();
    expect(one(f, 'credits')).toBeNull();
  });

  it('toggles the mute button', () => {
    const f = setup();
    const mute = one<HTMLButtonElement>(f, 'mute');
    expect(mute.getAttribute('aria-pressed')).toBe('false');
    mute.click();
    f.detectChanges();
    expect(mute.getAttribute('aria-pressed')).toBe('true');
  });
});
