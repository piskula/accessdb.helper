import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormControl, UntypedFormControl } from '@angular/forms';
import { MatDatepicker } from '@angular/material/datepicker';
import { Params, Router } from '@angular/router';
import { finalize, map, Observable, startWith, takeUntil, tap } from 'rxjs';
import { UserManagementService, UserSimpleDTO } from '@cpm/api'

import { BaseComponent } from '../../common-components/components/base-component/base.component';
import { RankingTools } from '../ranking-tools';

import { Moment } from 'moment';
import { RankingSetupService } from './ranking-setup.service';

@Component({
  selector: 'app-ranking-setup',
  templateUrl: './ranking-setup.component.html',
  styleUrls: ['./ranking-setup.component.scss'],
})
export class RankingSetupComponent extends BaseComponent implements OnInit {

  loadingUsers = false;
  users: UserSimpleDTO[] = [];
  userFilter = new UntypedFormControl('');
  filteredUsers: Observable<UserSimpleDTO[]>;

  constructor(
    private router: Router,
    private formBuilder: FormBuilder,
    private userManagementService: UserManagementService,
    public service: RankingSetupService,
  ) { super() }

  ngOnInit(): void {
    this.loadUsers();
    this.registerUserSearchPipe();
  }

  private formToParams(): Params {
    const form = this.service.filterForm.getRawValue();
    return {
      ...(form.userId ? { userId: form.userId } : undefined),
      dateFrom: form.dateFrom.format('YYYY-MM-DD'),
      dateTo: form.dateTo.format('YYYY-MM-DD'),
      ...(form.allowInconsistentData ? undefined : { allowInconsistentData: false }),
    };
  }

  private loadUsers() {
    this.loadingUsers = true;
    this.userManagementService.listAllSimple()
      .pipe(
        takeUntil(this.destroyed$),
        finalize(() => this.loadingUsers = false),
        tap((res: UserSimpleDTO[]) => this.users = res),
      ).subscribe();
  }

  private registerUserSearchPipe() {
    this.filteredUsers = this.userFilter.valueChanges.pipe(
      startWith(''),
      takeUntil(this.destroyed$),
      tap(value => {
        if (typeof value !== 'string') {
          this.userId.setValue(value?.id);
        } else if (value !== '') {
          this.userId.setValue(0);
        }
      }),
      map(value => (typeof value === 'string') ? RankingSetupComponent._userSearch(value, this.users) : []),
    );
  }

  displayUserFn(user: UserSimpleDTO): string {
    return user ? (user?.firstName + ' ' + user?.lastName).normalize('NFD') : '';
  }

  setMonthAndYear(normalizedMonthAndYear: Moment, datepicker: MatDatepicker<Moment>, isFrom: boolean) {
    const ctrl =  isFrom ? this.dateFrom : this.dateTo
    ctrl.setValue(RankingTools.cutMonth(normalizedMonthAndYear, isFrom));
    datepicker.close();
  }

  performCalculation() {
    this.router.navigate(['app', 'ranking', 'calculation'], { queryParams: this.formToParams(), queryParamsHandling: '' });
  }

  get userId(): FormControl<number | null> { return this.service.filterForm.controls.userId; }
  get dateFrom(): FormControl<Moment> { return this.service.filterForm.controls.dateFrom; }
  get dateTo(): FormControl<Moment> { return this.service.filterForm.controls.dateTo; }


  private static _userSearch(key: string, allUsers: UserSimpleDTO[]): UserSimpleDTO[] {
    const filterValue = this.normalize(key.toLowerCase());
    return allUsers.filter(user =>
      this.normalize(`${user.firstName} ${user.lastName}`!.toLowerCase()).startsWith(filterValue) ||
      this.normalize(`${user.lastName} ${user.firstName}`!.toLowerCase()).startsWith(filterValue) ||
      user.id!.toString() === filterValue
    ).slice(0, 20);
  }

  private static normalize(value: string): string {
    return value.normalize("NFD").replace(/[\u0300-\u036f]/g, '');
  }

}
