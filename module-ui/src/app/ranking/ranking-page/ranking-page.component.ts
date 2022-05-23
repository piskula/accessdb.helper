import {ChangeDetectionStrategy, Component, ViewChild} from '@angular/core';
import { FormBuilder, FormControl, FormGroup, Validators } from "@angular/forms";
import { MatDatepicker } from "@angular/material/datepicker";
import { MatStepper } from "@angular/material/stepper";
import { RankingOutputDTO, UserRankingCalculatorService } from '@cpm/api'

import * as _moment from 'moment';
import { Moment } from 'moment';
const moment = _moment;

@Component({
  selector: 'app-ranking-page',
  templateUrl: './ranking-page.component.html',
  styleUrls: ['./ranking-page.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class RankingPageComponent {
  @ViewChild('stepper') private stepper: MatStepper;

  userSelectGroup: FormGroup;
  dateRangeGroup: FormGroup;

  result: RankingOutputDTO | null = null;

  constructor(
    private formBuilder: FormBuilder,
    private userRankingCalculatorService: UserRankingCalculatorService,
  ) {}

  ngOnInit() {
    this.resetForms();
  }

  private resetForms() {
    this.userSelectGroup = this.formBuilder.group({
      userId: ['', Validators.required],
    });
    this.dateRangeGroup = this.formBuilder.group({
      dateFrom: [moment(), Validators.required],
      dateTo: [moment(), Validators.required],
      hasSuccessfulResult: [false, Validators.requiredTrue],
    });
  }

  setMonthAndYear(normalizedMonthAndYear: Moment, datepicker: MatDatepicker<Moment>, isFrom: boolean) {
    const ctrl =  isFrom ? this.dateFrom() : this.dateTo()
    const ctrlValue = ctrl.value;
    ctrlValue.month(normalizedMonthAndYear.month());
    ctrlValue.year(normalizedMonthAndYear.year());
    ctrl.setValue(isFrom ? ctrlValue.startOf('month') : ctrlValue.endOf('month'));
    datepicker.close();
  }

  dateFrom(): FormControl {
    // @ts-ignore
    return this.dateRangeGroup.get('dateFrom');
  }

  dateTo(): FormControl {
    // @ts-ignore
    return this.dateRangeGroup.get('dateTo');
  }

  performCalculation() {
    this.result = null;
    // @ts-ignore
    this.dateRangeGroup.get('hasSuccessfulResult').setValue(false);

    if (this.dateFrom().valid && this.dateTo().valid && this.userSelectGroup.valid) {
      this.userRankingCalculatorService.calculateRanking({
        // @ts-ignore
        userId: this.userSelectGroup.get('userId').value,
        startDate: this.dateFrom().value.format('YYYY-MM-DD'),
        endDate: this.dateTo().value.format('YYYY-MM-DD'),
      }).subscribe(res => {
        this.result = res;
        // @ts-ignore
        this.dateRangeGroup.get('hasSuccessfulResult').setValue(true);
        this.stepper.next();
      });
    }
  }

  reset() {
    this.stepper.reset();
    this.resetForms();
  }

}
