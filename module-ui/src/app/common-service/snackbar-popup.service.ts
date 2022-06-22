import { Injectable } from "@angular/core";
import { MatSnackBar } from "@angular/material/snack-bar";
import { SnackbarData, SnackbarPopupComponent } from "./snackbar-popup/snackbar-popup.component";

@Injectable({ providedIn: 'root' })
export class SnackbarPopupService {

  private MAX_SUCCESS_SNACK_DURATION_SECONDS = 3;
  private MAX_ERROR_SNACK_DURATION_SECONDS = 15;

  constructor(
    private snackBar: MatSnackBar,
  ) {
  }

  createSuccessPopup(title: String) {
    this.snackBar.openFromComponent(SnackbarPopupComponent, {
      duration: this.MAX_SUCCESS_SNACK_DURATION_SECONDS * 1000,
      data: {
        type: 'success',
        title: title,
      } as SnackbarData,
      horizontalPosition: 'right',
      verticalPosition: 'top',
      panelClass: ['success-snackbar'],
    });
  }

  createErrorPopup(title: String, detailMessages: Array<string> = []) {
    this.snackBar.openFromComponent(SnackbarPopupComponent, {
      duration: this.MAX_ERROR_SNACK_DURATION_SECONDS * 1000,
      data: {
        type: 'error',
        title: title,
        detailMessages: detailMessages,
      } as SnackbarData,
      horizontalPosition: 'right',
      verticalPosition: 'top',
      panelClass: ['error-snackbar'],
    });
  }

}
