/*
 * SoundService
 * Plays short game sounds made with the Web Audio API (no audio files to ship).
 * The AudioContext is created on the first sound, which always follows a key press,
 * so the browser's autoplay rules allow it. In tests (no AudioContext) it does nothing.
 */
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class SoundService {
  private context: AudioContext | null = null;

  /** Hit by an enemy: a harsh buzz that drops in pitch. */
  enemyHit(): void {
    this.withContext((ctx, t) => {
      this.tone(ctx, 'sawtooth', 440, 90, t, 0.45, 0.25);
      this.tone(ctx, 'square', 220, 55, t, 0.45, 0.08);
    });
  }

  /** Fell into a well: a falling whistle, then a dull thud at the bottom. */
  wellFall(): void {
    this.withContext((ctx, t) => {
      this.tone(ctx, 'sine', 900, 120, t, 0.7, 0.22);
      this.tone(ctx, 'triangle', 90, 40, t + 0.7, 0.25, 0.35);
    });
  }

  /** Last life lost: three slow descending notes. */
  gameOver(): void {
    this.withContext((ctx, t) => {
      [392, 330, 262].forEach((freq, i) => {
        this.tone(ctx, 'triangle', freq, freq, t + i * 0.32, 0.3, 0.22);
      });
      this.tone(ctx, 'triangle', 196, 98, t + 0.96, 0.9, 0.25);
    });
  }

  private withContext(play: (ctx: AudioContext, now: number) => void): void {
    try {
      if (this.context === null) {
        if (typeof AudioContext === 'undefined') return;
        this.context = new AudioContext();
      }
      const ctx = this.context;
      if (ctx.state === 'suspended') void ctx.resume();
      play(ctx, ctx.currentTime);
    } catch {
      // Sound is decoration: never let it break the game.
    }
  }

  /** One note sliding from `from` Hz to `to` Hz, with a quick fade-in and a fade-out. */
  private tone(
    ctx: AudioContext,
    type: OscillatorType,
    from: number,
    to: number,
    start: number,
    duration: number,
    volume: number,
  ): void {
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(from, start);
    osc.frequency.exponentialRampToValueAtTime(to, start + duration);
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.exponentialRampToValueAtTime(volume, start + 0.02);
    gain.gain.exponentialRampToValueAtTime(0.0001, start + duration);
    osc.connect(gain).connect(ctx.destination);
    osc.start(start);
    osc.stop(start + duration + 0.05);
  }
}
