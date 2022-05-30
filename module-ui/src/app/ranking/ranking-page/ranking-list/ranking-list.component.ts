import { Component, Input } from '@angular/core';
import { UserSimpleDTO, UserWithRankingDTO } from '@cpm/api'

@Component({
  selector: 'app-ranking-list',
  templateUrl: './ranking-list.component.html',
  styleUrls: ['./ranking-list.component.scss'],
})
export class RankingListComponent {

  displayedColumns: string[] = ['name', 'personalRanking', 'bonusFromChildrenLife', 'bonusFromChildrenDeath'];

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
