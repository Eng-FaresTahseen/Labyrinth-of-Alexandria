/*
 * GameOverComponent (VIEW)
 * Overlay shown when the SERVER says the game is WON or LOST (state.status), never because the
 * client counted lives. Shows the server's score. Reads: GameStore.state.
 * Forwards user actions: "Play again" -> GameStore.restart, "New game" -> GameStore.newGame.
 */
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { GameStore } from '../../services/game.store';

@Component({
  selector: 'app-game-over',
  templateUrl: './game-over.component.html',
  styleUrl: './game-over.component.css',
})
export class GameOverComponent {
  protected readonly store = inject(GameStore);
  private readonly router = inject(Router);

  protected playAgain(): void {
    void this.store.restart();
  }

  protected async newGame(): Promise<void> {
    await this.store.newGame();
    await this.router.navigate(['/']);
  }
}
