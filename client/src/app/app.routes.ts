import { Routes } from '@angular/router';
import { GamePageComponent } from './features/game/game-page.component';
import { StartScreenComponent } from './features/start/start-screen.component';

export const routes: Routes = [
  { path: '', component: StartScreenComponent },
  { path: 'game/:id', component: GamePageComponent },
  { path: '**', redirectTo: '' },
];
