import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { catchError, EMPTY, Observable, throwError } from "rxjs";
import { SnackbarPopupService } from "./snackbar-popup.service";

@Injectable()
export class GlobalErrorInterceptor implements HttpInterceptor {

  constructor(
    private snackBarPopusService: SnackbarPopupService,
  ) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(req).pipe(
      catchError(err => {
        if (err.status === 422 && err.error?.type) {
          const error = err.error as ErrorDTO;
          this.snackBarPopusService.createErrorPopup(error.message, error.detailMessages);
          return EMPTY;
        } else {
          this.snackBarPopusService.createErrorPopup(
            `HTTP ${err.status} Internal Server Error`,
            ['We are unable to provide more details right now 😔', 'Please, check the server log.']);
          return throwError(err);
        }
      })
    );
  }

}

export interface ErrorDTO {
  type: string,
  message: string,
  detailMessages: Array<string>;
}
