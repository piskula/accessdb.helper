import { Component, HostBinding } from '@angular/core';
import { ThemeService } from "./theme/theme.service";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {

  @HostBinding('class')
  componentCssClass = 'light-theme';

  constructor(
    public themeService: ThemeService,
  ) {
    themeService.$currentTheme
      .subscribe(theme => this.componentCssClass = theme);
  }

  onSetTheme(theme: string): void {
    this.themeService.$currentTheme.next(theme);
  }

}
