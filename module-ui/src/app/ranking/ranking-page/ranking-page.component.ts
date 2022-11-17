import { Component, ViewChild} from '@angular/core';
import { UntypedFormBuilder, UntypedFormControl, UntypedFormGroup, Validators } from "@angular/forms";
import { HttpClient, HttpErrorResponse, HttpResponse } from "@angular/common/http";
import { MatDatepicker } from "@angular/material/datepicker";
import { MatStepper } from "@angular/material/stepper";
import { catchError, finalize, map, Observable, of, share, startWith, take, tap } from "rxjs";
import { RankingOutputDTO, UserManagementService, UserRankingCalculatorService, UserSimpleDTO } from '@cpm/api'

import * as _moment from 'moment';
import { Moment } from 'moment';
const moment = _moment;
import { SnackbarPopupService } from "../../common-service/snackbar-popup.service";

@Component({
  selector: 'app-ranking-page',
  templateUrl: './ranking-page.component.html',
  styleUrls: ['./ranking-page.component.scss'],
})
export class RankingPageComponent {
  @ViewChild('stepper') private stepper: MatStepper;

  loadingUsers = false;
  users: UserSimpleDTO[] = [];
  userFilter = new UntypedFormControl();
  filteredUsers: Observable<UserSimpleDTO[]>;

  loadingResults = false;
  loadingExcel = false;
  loadingAccessSave = false;
  result: RankingOutputDTO | null = null;

  userSelectGroup: UntypedFormGroup;
  dateRangeGroup: UntypedFormGroup;


  constructor(
    private formBuilder: UntypedFormBuilder,
    private userRankingCalculatorService: UserRankingCalculatorService,
    private userManagementService: UserManagementService,
    private httpClient: HttpClient,
    private snackBarPopupService: SnackbarPopupService,
  ) {}

  ngOnInit() {
    this.resetForms();
    this.loadUsers();
    this.registerUserSearchPipe();
  }

  private loadUsers() {
    this.loadingUsers = true;
    this.userManagementService.listAllSimple()
      .pipe(
        take(1),
        finalize(() => this.loadingUsers = false),
      )
      .subscribe((res: UserSimpleDTO[]) => {
        this.users = res;
      });
  }

  private registerUserSearchPipe() {
    this.filteredUsers = this.userFilter.valueChanges.pipe(
      // TODO until destroyed
      startWith(''),
      tap(value => {
        if (typeof value !== 'string') {
          this.userId.setValue(value?.id);
          this.stepper.next();
        } else {
          this.userId.setValue(null);
        }
      }),
      map(value => (typeof value === 'string') ? this._userSearch(value) : []),
    );
  }

  private resetForms() {
    this.userFilter.setValue('');
    this.userSelectGroup = this.formBuilder.group({
      userId: ['', Validators.required],
    });
    this.dateRangeGroup = this.formBuilder.group({
      dateFrom: [moment(), Validators.required],
      dateTo: [moment(), Validators.required],
      allowInconsistentData: [false, Validators.required],
      hasSuccessfulResult: [false, Validators.requiredTrue],
    });
  }

  get userId(): UntypedFormControl {
    return this.userSelectGroup.get('userId') as UntypedFormControl;
  }

  private _userSearch(key: string): UserSimpleDTO[] {
    const filterValue = this.normalize(key.toLowerCase());
    return this.users.filter(user =>
      this.normalize(`${user.firstName} ${user.lastName}`!.toLowerCase()).startsWith(filterValue) ||
      this.normalize(`${user.lastName} ${user.firstName}`!.toLowerCase()).startsWith(filterValue) ||
      user.id!.toString() === filterValue
    ).slice(0, 20);
  }

  private normalize(value: string): string {
    return value.normalize("NFD").replace(/[\u0300-\u036f]/g, '');
  }

  displayUserFn(user: UserSimpleDTO): string {
    return user ? (user?.firstName + ' ' + user?.lastName).normalize('NFD') : '';
  }

  setMonthAndYear(normalizedMonthAndYear: Moment, datepicker: MatDatepicker<Moment>, isFrom: boolean) {
    const ctrl =  isFrom ? this.dateFrom : this.dateTo
    const ctrlValue = ctrl.value;
    ctrlValue.month(normalizedMonthAndYear.month());
    ctrlValue.year(normalizedMonthAndYear.year());
    ctrl.setValue(isFrom ? ctrlValue.startOf('month') : ctrlValue.endOf('month'));
    datepicker.close();
  }

  get dateFrom(): UntypedFormControl {
    return (this.dateRangeGroup.get('dateFrom')) as UntypedFormControl;
  }

  get dateTo(): UntypedFormControl {
    return (this.dateRangeGroup.get('dateTo')) as UntypedFormControl;
  }

  get allowInconsistentData(): UntypedFormControl {
    return (this.dateRangeGroup.get('allowInconsistentData')) as UntypedFormControl;
  }

  performCalculation() {
    this.result = null;
    this.loadingResults = true;
    this.dateRangeGroup.get('hasSuccessfulResult')!.setValue(false);

    if (this.dateFrom.valid && this.dateTo.valid && this.userSelectGroup.valid) {
      const userId: number = this.userSelectGroup.get('userId')!.value;
      const startDate: string = this.dateFrom.value.format('YYYY-MM-DD');
      const endDate: string = this.dateTo.value.format('YYYY-MM-DD');
      const onlyConsistentData: boolean = !this.allowInconsistentData.value;

      this.userRankingCalculatorService.calculateRanking(endDate, onlyConsistentData, startDate, userId).pipe(
        take(1),
        finalize(() => this.loadingResults = false),
      ).subscribe((res: RankingOutputDTO) => {
        this.result = res;
        this.dateRangeGroup.get('hasSuccessfulResult')!.setValue(true);
        this.stepper.next();
      });
    }
  }

  performCalculationAndSaveToExcel() {
    this.loadingExcel = true;

    if (this.dateFrom.valid && this.dateTo.valid && this.userSelectGroup.valid) {
      const userId = this.userSelectGroup.get('userId')!.value;
      const startDate = this.dateFrom.value.format('YYYY-MM-DD');
      const endDate = this.dateTo.value.format('YYYY-MM-DD');
      const onlyConsistentData: boolean = !this.allowInconsistentData.value;
      this.download(`/api/ranking/excel?userId=${userId}&startDate=${startDate}&endDate=${endDate}&onlyConsistentData=${onlyConsistentData}`, 'default.xlsx')
        .pipe(
          take(1),
          finalize(() => this.loadingExcel = false),
        ).subscribe();
    }
  }

  performCalculationAndStoreToAccess() {
    this.loadingAccessSave = true;

    if (this.dateFrom.valid && this.dateTo.valid && this.userSelectGroup.valid) {
      const userId = this.userSelectGroup.get('userId')!.value;
      const startDate = this.dateFrom.value.format('YYYY-MM-DD');
      const endDate = this.dateTo.value.format('YYYY-MM-DD');
      const onlyConsistentData: boolean = !this.allowInconsistentData.value;

      this.userRankingCalculatorService.calculateRankingAndSaveToAccess(endDate, onlyConsistentData, startDate, userId).pipe(
        take(1),
        finalize(() => this.loadingAccessSave = false),
      ).subscribe(() => {
        this.snackBarPopupService.createSuccessPopup('Results successfully stored in Access');
      });
    }
  }

  // TODO refactor, make more generic
  private download(url: string, defaultFilename: string): Observable<HttpResponse<Blob> | null> {
    const result = this.httpClient.get<Blob>(url, {
      observe: 'response',
      responseType: 'blob' as 'json'
    }).pipe(
      take(1),
      tap(response => {
        const binaryData = [response?.body as Blob];
        const objectUrl = window.URL.createObjectURL(new Blob(binaryData));
        const link = document.createElement('a');
        const contentDispositionHeader = response?.headers.get('content-disposition');
        const indexOfFilenameLabel = contentDispositionHeader?.indexOf('filename=') || -1;
        const filename = indexOfFilenameLabel ? contentDispositionHeader?.substr(indexOfFilenameLabel + 10, contentDispositionHeader?.length - indexOfFilenameLabel - 11) || defaultFilename : defaultFilename;
        document.body.appendChild(link);
        link.setAttribute('style', 'display: none');
        link.setAttribute('target', 'blank');
        link.href = objectUrl;
        link.download = filename;
        link.click();
        window.URL.revokeObjectURL(objectUrl);
        link.remove();
      }),
      catchError((error: HttpErrorResponse) => {
          console.error('Failed to download the file', error);
          return of(null);
        }
      ),
      share()
    );
    result.subscribe();
    return result;
  }

  reset() {
    this.stepper.reset();
    this.resetForms();
  }

}
