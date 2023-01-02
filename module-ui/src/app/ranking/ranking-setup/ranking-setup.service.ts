import { Injectable } from '@angular/core';
import { FormBuilder, FormControl, Validators } from '@angular/forms';

import * as _moment from 'moment';
import { Moment } from 'moment';
const moment = _moment;

@Injectable()
export class RankingSetupService {

  filterForm = this.formBuilder.nonNullable.group({
    userId: new FormControl<number>(0, Validators.min(1)),
    dateFrom: new FormControl<Moment>(moment(), { nonNullable: true }),
    dateTo: new FormControl<Moment>(moment(), { nonNullable: true }),
    allowInconsistentData: new FormControl<boolean>(true, { nonNullable: true }),
  });

  constructor(private formBuilder: FormBuilder) { }

}
