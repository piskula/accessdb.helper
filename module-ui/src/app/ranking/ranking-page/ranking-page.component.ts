import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpResponse } from '@angular/common/http';
import { ActivatedRoute, Params } from '@angular/router';
import { catchError, finalize, map, Observable, of, share, take, takeUntil, tap } from 'rxjs';
import { RankingOutputDTO, UserRankingCalculatorService } from '@cpm/api'

import { BaseComponent } from '../../common-components/components/base-component/base.component';
import { RankingTools } from '../ranking-tools';
import { SnackbarPopupService } from '../../common-service/snackbar-popup.service';

import * as _moment from 'moment';
const moment = _moment;

@Component({
  selector: 'app-ranking-page',
  templateUrl: './ranking-page.component.html',
  styleUrls: ['./ranking-page.component.scss'],
})
export class RankingPageComponent extends BaseComponent implements OnInit {

  loadingResults = false;
  loadingExcel = false;
  loadingAccessSave = false;
  result: RankingOutputDTO | null = null;

  userId: number;
  startDate: string;
  endDate: string;
  onlyConsistentData: boolean;

  constructor(
    private route: ActivatedRoute,
    private userRankingCalculatorService: UserRankingCalculatorService,
    private httpClient: HttpClient,
    private snackBarPopupService: SnackbarPopupService,
  ) {
    super();
  }

  ngOnInit(): void {
    const params = this.route.snapshot.queryParams;
    const filtersFromUrl = this.paramsToForm(params);

    this.userId = filtersFromUrl.userId;
    this.startDate = params.dateFrom;
    this.endDate = params.dateTo;
    this.onlyConsistentData = !filtersFromUrl.allowInconsistentData;

    this.performCalculation();
  }

  private paramsToForm(queryParams: Params): any {
    return {
      userId: queryParams.userId ?? undefined,
      dateFrom: queryParams.dateFrom ? moment(queryParams.dateFrom, 'YYYY-MM-DD') : RankingTools.cutMonth(moment(), true),
      dateTo: queryParams.dateTo ? moment(queryParams.dateTo, 'YYYY-MM-DD') : RankingTools.cutMonth(moment(), false),
      allowInconsistentData: queryParams.allowInconsistentData ?? true,
    };
  }

  private performCalculation() {
    this.result = null;
    this.loadingResults = true;

    this.userRankingCalculatorService.calculateRanking(this.endDate, this.onlyConsistentData, this.startDate, this.userId).pipe(
      takeUntil(this.destroyed$),
      finalize(() => this.loadingResults = false),
      map((res: RankingOutputDTO) => this.result = res),
    ).subscribe();
  }

  performCalculationAndSaveToExcel() {
    this.loadingExcel = true;

    this.download(`/api/ranking/excel?userId=${this.userId}&startDate=${this.startDate}&endDate=${this.endDate}&onlyConsistentData=${this.onlyConsistentData}`, 'default.xlsx')
      .pipe(
        takeUntil(this.destroyed$),
        finalize(() => this.loadingExcel = false),
      ).subscribe();
  }

  performCalculationAndStoreToAccess() {
    this.loadingAccessSave = true;

    this.userRankingCalculatorService.calculateRankingAndSaveToAccess(this.endDate, this.onlyConsistentData, this.startDate, this.userId).pipe(
      takeUntil(this.destroyed$),
      finalize(() => this.loadingAccessSave = false),
    ).subscribe(() => {
      this.snackBarPopupService.createSuccessPopup('Results successfully stored in Access');
    });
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

}
