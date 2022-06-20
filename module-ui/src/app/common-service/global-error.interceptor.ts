import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { MatSnackBar } from "@angular/material/snack-bar";
import { catchError, EMPTY, Observable, throwError } from "rxjs";
import { ErrorSnackbarComponent } from "./error-snackbar/error-snackbar.component";

@Injectable()
export class GlobalErrorInterceptor implements HttpInterceptor {

  private MAX_ERROR_SNACK_DURATION_SECONDS = 15;

  constructor(
    private snackBar: MatSnackBar,
  ) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(req).pipe(
      catchError(err => {
        if (err.status === 422 && err.error?.type) {
          const error = err.error as ErrorDTO;
          this.snackBar.openFromComponent(ErrorSnackbarComponent, {
            duration: this.MAX_ERROR_SNACK_DURATION_SECONDS * 1000,
            data: error,
          });
          return EMPTY;
        } else {
          return throwError(err);
        }
      })
    );
  }

}

export interface ErrorDTO {
  type: String,
  message: String,
  detailMessages: Array<String>;
}
