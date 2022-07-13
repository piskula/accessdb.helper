import {Component, EventEmitter, Output} from '@angular/core';

@Component({
  selector: 'main-header',
  templateUrl: './main-header.component.html',
  styleUrls: ['./main-header.component.scss']
})
export class MainHeaderComponent {

  @Output() toggleSidenav = new EventEmitter<void>();

  constructor() {}

}
