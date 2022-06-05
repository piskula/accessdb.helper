import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { SharedModule } from "@common/shared-module";
import { routes } from './dashboard-routing.module';
import { DashboardPageComponent } from "./dashboard-page/dashboard-page.component";

@NgModule({
  declarations: [
    DashboardPageComponent,
  ],
  imports: [
    RouterModule.forChild(routes),

    SharedModule,
  ],
})
export class DashboardModule {
}
