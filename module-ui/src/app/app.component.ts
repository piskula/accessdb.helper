import { Component } from '@angular/core';
import { UserRankingCalculatorService } from '@cpm/api'

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'module-ui';

  constructor(
    // TODO remove this
    private userRankingCalculatorService: UserRankingCalculatorService
  ) {
    userRankingCalculatorService.calculateRanking().subscribe();
  }
}
