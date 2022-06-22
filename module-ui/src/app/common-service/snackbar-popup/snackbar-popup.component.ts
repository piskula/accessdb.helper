import { Component, Inject } from '@angular/core';
import { MAT_SNACK_BAR_DATA, MatSnackBarRef } from "@angular/material/snack-bar";

@Component({
  selector: 'app-snackbar-popup',
  templateUrl: './snackbar-popup.component.html',
  styleUrls: ['./snackbar-popup.component.scss'],
})
export class SnackbarPopupComponent {

  constructor(
    public snackRef: MatSnackBarRef<SnackbarPopupComponent>,
    @Inject(MAT_SNACK_BAR_DATA) public data: SnackbarData,
  ) {
  }

}

export interface SnackbarData {
  type: 'success' | 'error';
  title: String;
  detailMessages: Array<String>;
}
