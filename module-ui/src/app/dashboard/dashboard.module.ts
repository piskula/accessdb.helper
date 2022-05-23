import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { DashboardPageComponent } from "./dashboard-page/dashboard-page.component";

import { routes } from './dashboard-routing.module';

@NgModule({
  declarations: [
    DashboardPageComponent,
  ],
  imports: [
    RouterModule.forChild(routes),
  ],
})
export class DashboardModule {
}
