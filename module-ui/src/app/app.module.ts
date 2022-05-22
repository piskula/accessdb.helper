import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from "@angular/common/http";
import { ApiModule, BASE_PATH } from '@cpm/api';

import { AppComponent } from './app.component';

@NgModule({
  declarations: [
    AppComponent,
  ],
  imports: [
    ApiModule,
    BrowserModule,
    HttpClientModule,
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
