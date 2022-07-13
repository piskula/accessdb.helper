import {Component, NgZone, OnDestroy, OnInit, ViewChild, ViewEncapsulation} from '@angular/core';
import {combineLatest, map, Observable, Subscription} from "rxjs";
import {ActivatedRoute, Params} from "@angular/router";
import {MatDrawerToggleResult, MatSidenav} from "@angular/material/sidenav";
import {BreakpointObserver} from "@angular/cdk/layout";

const EXTRA_SMALL_WIDTH_BREAKPOINT = 720;
const SMALL_WIDTH_BREAKPOINT = 959;

@Component({
  selector: 'app-component-sidenav',
  templateUrl: './app-main-navigation-wrapper.component.html',
  styleUrls: ['./app-main-navigation-wrapper.component.scss'],
  encapsulation: ViewEncapsulation.None,
})
export class AppMainNavigationWrapperComponent implements OnInit, OnDestroy {

  @ViewChild(MatSidenav)
  sidenav!: MatSidenav;

  params$: Observable<Params> | undefined;
  isExtraScreenSmall$: Observable<boolean>;
  isScreenSmall$: Observable<boolean>;

  private subscriptions = new Subscription();

  constructor(
    private _route: ActivatedRoute,
    // TODO solve navigation on small screens
    // https://github.com/angular/material.angular.io/blob/93b824ab1d88957d39cfc45f36a88d3abe3cfd9a/src/app/pages/component-sidenav/component-sidenav.ts
    // private _navigationFocusService: NavigationFocusService,
    zone: NgZone,
    breakpoints: BreakpointObserver,
  ) {
    this.isExtraScreenSmall$ =
      breakpoints.observe(`(max-width: ${EXTRA_SMALL_WIDTH_BREAKPOINT}px)`)
        .pipe(map(breakpoint => breakpoint.matches));
    this.isScreenSmall$ = breakpoints.observe(`(max-width: ${SMALL_WIDTH_BREAKPOINT}px)`)
      .pipe(map(breakpoint => breakpoint.matches));
  }

  ngOnInit(): void {
    // Combine params from all of the path into a single object.
    this.params$ = combineLatest(
      this._route.pathFromRoot.map(route => route.params), Object.assign);
  }

  ngOnDestroy() {
    this.subscriptions.unsubscribe();
  }

  toggleSidenav(sidenav: MatSidenav): Promise<MatDrawerToggleResult> {
    return sidenav.toggle();
  }

}
