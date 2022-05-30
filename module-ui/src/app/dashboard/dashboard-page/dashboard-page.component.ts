import { ChangeDetectionStrategy, Component } from '@angular/core';

export interface Tile {
  cols: number;
  rows: number;
  text: string;
}

@Component({
  selector: 'app-dashboard-page',
  templateUrl: './dashboard-page.component.html',
  styleUrls: ['./dashboard-page.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashboardPageComponent {

  tiles: Tile[] = [
    {text: 'Welcome back, Awesome User!', cols: 3, rows: 2},
    {text: 'Interesting chart', cols: 1, rows: 4},
    {text: 'Overview', cols: 1, rows: 2},
    {text: 'Whatever', cols: 2, rows: 2},
  ];

}
