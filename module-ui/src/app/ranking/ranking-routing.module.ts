import { Routes } from '@angular/router';
import { RankingSetupComponent } from './ranking-setup/ranking-setup.component';
import { RankingPageComponent } from './ranking-page/ranking-page.component';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'setup',
  },
  {
    path: 'setup',
    component: RankingSetupComponent
  },
  {
    path: 'calculation',
    component: RankingPageComponent
  }
];
