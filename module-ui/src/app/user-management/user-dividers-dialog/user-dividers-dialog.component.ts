import { Component, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from "@angular/material/dialog";
import { take, finalize, tap } from "rxjs";
import { UserManagementService, UserDTO, UserShareDTO } from '@cpm/api';
import { FormBuilder } from "@angular/forms";

export interface UserDividersDialogData {
  user: UserDTO;
}

@Component({
  selector: 'app-user-dividers-dialog',
  templateUrl: './user-dividers-dialog.component.html',
  styleUrls: ['./user-dividers-dialog.component.scss'],
})
export class UserDividersDialogComponent implements OnInit {

  displayedColumns: string[] = ['user', 'lifeBonus', 'deathBonus'];

  isLoadingResults = true;
  selectedShareForm = this.formBuilder.nonNullable.control(0);
  shares: UserShareDTO[] = [];
  selectedShare: UserShareDTO;

  constructor(
    public dialogRef: MatDialogRef<UserDividersDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: UserDividersDialogData,
    private userService: UserManagementService,
    private formBuilder: FormBuilder,
  ) {}

  ngOnInit(): void {
    this.isLoadingResults = true;
    this.userService.retrieveSharesForUser(this.data.user.id!).pipe(
      take(1),
      finalize(() => this.isLoadingResults = false),
    ).subscribe(shares => {
      this.shares = shares;
      if (this.shares.length) {
        this.selectedShareForm.setValue(this.shares[0].id!);
      }
      // this.selectedDividerId = shares.length ? shares[0].id! : 0;
    });

    this.selectedShareForm.valueChanges.pipe(
      // TOOD unsubscribe
      tap(shareId => this.selectedShare = this.shares.find(share => share.id === shareId)!),
    ).subscribe();
  }

}
