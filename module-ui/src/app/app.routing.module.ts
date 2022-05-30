import {Routes} from '@angular/router';
import {AppMainNavigationWrapperComponent} from "./app-main-navigation-wrapper/app-main-navigation-wrapper.component";

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'app',
  },
  {
    path: 'app',
    component: AppMainNavigationWrapperComponent,
    children: [
      {path: '', pathMatch: 'full', redirectTo: 'dashboard'},
      {
        path: 'dashboard',
        loadChildren: () => import('./dashboard/dashboard.module').then(m => m.DashboardModule),
        data: {skipBreadcrumb: true},
      },
      {
        path: 'user-management',
        loadChildren: () => import('./user-management/user-management.module').then(m => m.UserManagementModule),
        data: {skipBreadcrumb: true},
      },
      {
        path: 'ranking',
        loadChildren: () => import('./ranking/ranking.module').then(m => m.RankingModule),
        data: {skipBreadcrumb: true},
      },
    ]
  },
];
