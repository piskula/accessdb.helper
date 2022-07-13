import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HTTP_INTERCEPTORS, HttpClientModule } from "@angular/common/http";
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { RouterModule } from "@angular/router";
import { OverlayContainer } from "@angular/cdk/overlay";
import { ApiModule, BASE_PATH } from '@cpm/api';

import { SharedModule } from "@common/shared-module";
import { AppComponent } from './app.component';
import {
  AppMainNavigationWrapperComponent,
} from "./app-main-navigation-wrapper/app-main-navigation-wrapper.component";
import { MainNavigationComponent } from "./app-main-navigation-wrapper/main-navigation/main-navigation.component";
import { MainHeaderComponent } from "./app-main-navigation-wrapper/main-header/main-header.component";
import { MainFooterComponent } from "./app-main-navigation-wrapper/main-footer/main-footer.component";
import { SnackbarPopupComponent } from "./common-service/snackbar-popup/snackbar-popup.component";
import { GlobalErrorInterceptor } from "./common-service/global-error.interceptor";
import { ThemeService } from "./theme/theme.service";
import { routes } from "./app.routing.module";

@NgModule({
  declarations: [
    AppComponent,
    AppMainNavigationWrapperComponent,
    MainNavigationComponent,
    MainHeaderComponent,
    MainFooterComponent,
    SnackbarPopupComponent,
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
    ThemeService,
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
export class AppModule {
  constructor(overlayContainer: OverlayContainer, themeService: ThemeService) {
    themeService.$currentTheme.subscribe(theme =>
      overlayContainer.getContainerElement().classList.value = `cdk-overlay-container ${theme}`
    );
  }
}
