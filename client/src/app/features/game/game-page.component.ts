/*
 * GamePageComponent (VIEW: layout of one game)
 * Puts the board, the HUD, the feedback, the controls and the game-over overlay together.
 * Reads store signals: state, error. Forwards user actions: board keys -> GameStore.move.
 * After a page reload the store is empty, so the page asks it to load the game in the URL.
 */
import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { GameStore } from '../../services/game.store';
import { GameBoardComponent } from '../board/game-board.component';
import { EventFeedbackComponent } from '../feedback/event-feedback.component';
import { HudComponent } from '../hud/hud.component';
import { GameControlsComponent } from './game-controls.component';
import { GameOverComponent } from './game-over.component';

@Component({
  selector: 'app-game-page',
  imports: [GameBoardComponent, HudComponent, EventFeedbackComponent, GameControlsComponent, GameOverComponent],
  templateUrl: './game-page.component.html',
  styleUrl: './game-page.component.css',
})
export class GamePageComponent implements OnInit {
  protected readonly store = inject(GameStore);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly ready = signal(false);

  constructor() {
    // If the game disappears while we are on this page (404 from the server), go back to the start.
    effect(() => {
      if (this.ready() && this.store.state() === null) {
        void this.router.navigate(['/']);
      }
    });
  }

  async ngOnInit(): Promise<void> {
    const id = this.route.snapshot.paramMap.get('id');
    if (id === null) {
      await this.router.navigate(['/']);
      return;
    }
    if (this.store.state()?.gameId !== id && !(await this.store.load(id))) {
      await this.router.navigate(['/']);
      return;
    }
    this.ready.set(true);
  }
}
