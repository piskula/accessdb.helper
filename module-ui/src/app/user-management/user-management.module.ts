import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from "@angular/common";

import { MatCardModule } from "@angular/material/card";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import { MatTableModule } from "@angular/material/table";
import { MatPaginatorModule } from "@angular/material/paginator";
import { MatSortModule } from "@angular/material/sort";
import { MatChipsModule } from "@angular/material/chips";
import { MatIconModule } from "@angular/material/icon";
import { MatDialogModule } from "@angular/material/dialog";
import { MatButtonModule } from "@angular/material/button";
import { MatTooltipModule } from "@angular/material/tooltip";

import { UserListComponent } from "./user-list/user-list.component";
import { UserDividersDialogComponent } from "./user-dividers-dialog/user-dividers-dialog.component";
import { routes } from './user-management-routing.module';

@NgModule({
  declarations: [
    UserListComponent,
    UserDividersDialogComponent,
  ],
  imports: [
    RouterModule.forChild(routes),

    CommonModule,

    MatCardModule,
    MatProgressSpinnerModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatChipsModule,
    MatIconModule,
    MatDialogModule,
    MatButtonModule,
    MatTooltipModule,
  ],
})
export class UserManagementModule {
}
