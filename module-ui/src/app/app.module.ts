import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HTTP_INTERCEPTORS, HttpClientModule } from "@angular/common/http";
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { RouterModule } from "@angular/router";
import { ApiModule, BASE_PATH } from '@cpm/api';

import { SharedModule } from "@common/shared-module";
import { AppComponent } from './app.component';
import { AppMainNavigationWrapperComponent } from "./app-main-navigation-wrapper/app-main-navigation-wrapper.component";
import { ErrorSnackbarComponent } from "./common-service/error-snackbar/error-snackbar.component";
import { GlobalErrorInterceptor } from "./common-service/global-error.interceptor";
import { routes } from "./app.routing.module";

@NgModule({
  declarations: [
    AppComponent,
    AppMainNavigationWrapperComponent,
    ErrorSnackbarComponent,
  ],
  imports: [
    ApiModule,
    BrowserModule,
    HttpClientModule,
    BrowserAnimationsModule,
    RouterModule.forRoot(routes),

    SharedModule,
  ],
  providers: [
    {
      provide: BASE_PATH,
      useValue: '.',
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: GlobalErrorInterceptor,
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule { }
