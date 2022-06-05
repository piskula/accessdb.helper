import { Component, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from "@angular/material/dialog";
import { take, finalize} from "rxjs";
import { UserManagementService, UserDTO, UserShareDTO } from '@cpm/api';

export interface UserDividersDialogData {
  user: UserDTO;
}

@Component({
  selector: 'app-user-dividers-dialog',
  templateUrl: './user-dividers-dialog.component.html',
  styleUrls: ['./user-dividers-dialog.component.scss'],
})
export class UserDividersDialogComponent implements OnInit {

  isLoadingResults = false;
  shares: UserShareDTO[] = [];

  constructor(
    public dialogRef: MatDialogRef<UserDividersDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: UserDividersDialogData,
    private userService: UserManagementService,
  ) {}

  ngOnInit(): void {
    this.isLoadingResults = true;
    this.userService.retrieveSharesForUser(this.data.user.id!).pipe(
      take(1),
      finalize(() => this.isLoadingResults = false),
    ).subscribe(shares => this.shares = shares);
  }

}
