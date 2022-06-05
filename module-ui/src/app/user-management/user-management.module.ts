import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { FormsModule, ReactiveFormsModule } from "@angular/forms";

import { SharedModule } from "@common/shared-module";
import { UserListComponent } from "./user-list/user-list.component";
import { UserDividersDialogComponent } from "./user-dividers-dialog/user-dividers-dialog.component";
import { routes } from './user-management-routing.module';

@NgModule({
  declarations: [
    UserListComponent,
    UserDividersDialogComponent,
  ],
  imports: [
    FormsModule,
    ReactiveFormsModule,
    RouterModule.forChild(routes),

    SharedModule,
  ],
})
export class UserManagementModule {
}
