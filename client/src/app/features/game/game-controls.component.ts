/*
 * GameControlsComponent (VIEW)
 * Buttons: Restart, Change level, and an on-screen direction pad (same moves as the keyboard).
 * Reads store signals: busy, state. Forwards user actions to GameStore: move, restart, newGame.
 */
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Direction } from '../../models';
import { GameStore } from '../../services/game.store';

@Component({
  selector: 'app-game-controls',
  templateUrl: './game-controls.component.html',
  styleUrl: './game-controls.component.css',
})
export class GameControlsComponent {
  protected readonly store = inject(GameStore);
  private readonly router = inject(Router);

  protected move(direction: Direction): void {
    void this.store.move(direction);
  }

  protected restart(): void {
    void this.store.restart();
  }

  /** A level change is a NEW game: the old one is deleted and the player picks again. */
  protected async changeLevel(): Promise<void> {
    await this.store.newGame();
    await this.router.navigate(['/']);
  }
}
