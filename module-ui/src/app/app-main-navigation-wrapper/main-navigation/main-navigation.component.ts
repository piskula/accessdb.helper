import {Component, Input} from '@angular/core';
import {Observable} from "rxjs";
import {Params} from "@angular/router";
import {animate, state, style, transition, trigger} from "@angular/animations";

@Component({
  selector: 'main-navigation',
  templateUrl: './main-navigation.component.html',
  animations: [
    trigger('bodyExpansion', [
      state('collapsed', style({height: '0px', display: 'none'})),
      state('expanded', style({height: '*', display: 'block'})),
      transition('expanded <=> collapsed', animate('225ms cubic-bezier(0.4,0.0,0.2,1)')),
    ]),
  ],
})
export class MainNavigationComponent {
  @Input() params$: Observable<Params> | undefined;
  currentItemId: string | undefined;

  links: DocItem[] = [
    { id: 'app/dashboard', name: 'Dashboard', icon: 'dashboard' },
    { id: 'app/user-management', name: 'User management', icon: 'person_search' },
    { id: 'app/ranking', name: 'Ranking', icon: 'insights' },
  ];

  constructor() {}
}

export interface DocItem {
  id: string;
  name: string;
  icon: string;
}
