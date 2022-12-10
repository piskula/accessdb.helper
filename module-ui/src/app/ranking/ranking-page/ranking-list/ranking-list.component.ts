import { AfterViewInit, Component, Input, OnChanges, SimpleChanges, ViewChild } from '@angular/core';
import { UserWithRankingDTO, UserSimpleDTO } from '@cpm/api';
import { MatSort } from "@angular/material/sort";
import { MatTableDataSource } from "@angular/material/table";
import { tap } from "rxjs";

@Component({
  selector: 'app-ranking-list',
  templateUrl: './ranking-list.component.html',
  styleUrls: ['./ranking-list.component.scss'],
})
export class RankingListComponent implements OnChanges, AfterViewInit {

  LevelEnum = UserSimpleDTO.LevelEnum;

  displayedColumns: string[] = ['nr', 'id', 'name', 'overall', 'personalRanking', 'overallLife',
    'bonusFromChildrenLife', 'overallDeath', 'bonusFromChildrenDeath', 'newClientsAmount'];
  displayedDescColumns: string[] = this.displayedColumns.map(col => `${col}-desc`);

  @ViewChild(MatSort) sort: MatSort;

  @Input()
  result: UserWithRankingDTO[] = [];

  dataSource: MatTableDataSource<UserWithRankingDTO> = new MatTableDataSource<UserWithRankingDTO>([]);

  ngOnChanges(changes: SimpleChanges): void {
    this.dataSource.data = this.result;
  }

  ngAfterViewInit(): void {
    this.sort.sortChange.pipe(
      tap(x => this.resortBy(x)),
    ).subscribe();
  }

  private resortBy(sort: Partial<MatSort>) {
    this.dataSource.data = this.result.sort(RankingListComponent.customSort(sort));
  }

  static customSort(sort: Partial<MatSort>): ((a: UserWithRankingDTO, b: UserWithRankingDTO) => number) {
    return (a: UserWithRankingDTO, b: UserWithRankingDTO) => {

      let valueA = 0;
      let valueB = 0;

      switch (sort.active) {
        case 'overall':
          valueA = a.personalRanking! + a.bonusFromChildrenLife! + a.bonusFromChildrenDeath!;
          valueB = b.personalRanking! + b.bonusFromChildrenLife! + b.bonusFromChildrenDeath!;
          break;
        case 'personalRanking':
          valueA = a.personalRanking!;
          valueB = b.personalRanking!;
          break;
        case 'bonusFromChildrenLife':
          valueA = a.bonusFromChildrenLife!;
          valueB = b.bonusFromChildrenLife!;
          break;
        case 'bonusFromChildrenDeath':
          valueA = a.bonusFromChildrenDeath!;
          valueB = b.bonusFromChildrenDeath!;
          break;
        case 'newClientsAmount':
          valueA = a.newClientsAmount!;
          valueB = b.newClientsAmount!;
          break;
      }

      if (sort.direction === 'asc') {
        return valueA - valueB;
      }
      return valueB - valueA;
    }
  }

}
