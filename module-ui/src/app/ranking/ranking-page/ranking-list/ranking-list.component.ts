import { Component, Input } from '@angular/core';
import { UserSimpleDTO, UserWithRankingDTO } from '@cpm/api'

@Component({
  selector: 'app-ranking-list',
  templateUrl: './ranking-list.component.html',
  styleUrls: ['./ranking-list.component.scss'],
})
export class RankingListComponent {

  displayedColumns: string[] = ['nr', 'id', 'name', 'overall', 'personalRanking', 'overallLife', 'bonusFromChildrenLife', 'overallDeath', 'bonusFromChildrenDeath'];
  displayedDescColumns: string[] = this.displayedColumns.map(col => `${col}-desc`);

  @Input()
  result: UserWithRankingDTO[] = [];

  toUserSimple(ranking: UserWithRankingDTO): UserSimpleDTO {
    return {
      id: ranking.user!.id,
      firstName: ranking.user!.firstName,
      lastName: ranking.user!.lastName,
      company: ranking.user!.company,
    }
  }

}
