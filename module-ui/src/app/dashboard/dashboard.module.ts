import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from "@angular/common";

import { MatGridListModule } from "@angular/material/grid-list";
import { MatCardModule } from "@angular/material/card";
import { MatIconModule } from "@angular/material/icon";

import { routes } from './dashboard-routing.module';
import { DashboardPageComponent } from "./dashboard-page/dashboard-page.component";

@NgModule({
  declarations: [
    DashboardPageComponent,
  ],
  imports: [
    RouterModule.forChild(routes),

    CommonModule,

    MatGridListModule,
    MatCardModule,
    MatIconModule,
  ],
})
export class DashboardModule {
}
