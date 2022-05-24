import { Component, Input } from '@angular/core';
import { UserWithRankingDTO } from '@cpm/api'

@Component({
  selector: 'app-ranking-list',
  templateUrl: './ranking-list.component.html',
  styleUrls: ['./ranking-list.component.scss'],
})
export class RankingListComponent {

  displayedColumns: string[] = ['name', 'personalRanking', 'bonusFromChildrenLife', 'bonusFromChildrenDeath'];

  @Input()
  result: UserWithRankingDTO[] = [];

}
