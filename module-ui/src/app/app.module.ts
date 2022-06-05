import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from "@angular/common/http";
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { RouterModule } from "@angular/router";
import { ApiModule, BASE_PATH } from '@cpm/api';

import { MatSidenavModule } from "@angular/material/sidenav";
import { MatButtonModule } from "@angular/material/button";
import { MatListModule } from "@angular/material/list";
import { MatIconModule } from "@angular/material/icon";

import { AppComponent } from './app.component';
import { AppMainNavigationWrapperComponent } from "./app-main-navigation-wrapper/app-main-navigation-wrapper.component";
import { routes } from "./app.routing.module";

@NgModule({
  declarations: [
    AppComponent,
    AppMainNavigationWrapperComponent,
  ],
  imports: [
    ApiModule,
    BrowserModule,
    HttpClientModule,
    BrowserAnimationsModule,
    RouterModule.forRoot(routes),

    MatSidenavModule,
    MatButtonModule,
    MatListModule,
    MatIconModule,
  ],
  providers: [
    {
      provide: BASE_PATH,
      useValue: '.',
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule { }
