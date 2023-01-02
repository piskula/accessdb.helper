import * as _moment from 'moment';
import { Moment } from 'moment';
const moment = _moment;

export class RankingTools {

  static cutMonth(normalizedMonthAndYear: Moment, isFrom: boolean): Moment {
    const result = moment();
    result.month(normalizedMonthAndYear.month());
    result.year(normalizedMonthAndYear.year());
    return isFrom ? result.startOf('month') : result.endOf('month');
  }

}
