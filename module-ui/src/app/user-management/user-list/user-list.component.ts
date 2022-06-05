import { AfterViewInit, Component, ViewChild } from '@angular/core';
import { MatSort } from "@angular/material/sort";
import { MatPaginator } from "@angular/material/paginator";
import { MatDialog } from "@angular/material/dialog";
import { UserDTO, UserManagementService } from '@cpm/api'
import { catchError, map, merge, of, startWith, switchMap, tap } from "rxjs";
import { UserDividersDialogComponent } from "../user-dividers-dialog/user-dividers-dialog.component";

@Component({
  selector: 'app-user-list',
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.scss'],
})
export class UserListComponent implements AfterViewInit {
  displayedColumns: string[] = ['Id', 'FirstName', 'LastName', 'Level', 'Sex', 'Birthday', 'Action'];
  data: UserDTO[] = [];

  resultsLength = 0;
  pageSize = 20;
  isLoadingResults = true;
  isRateLimitReached = false;

  @ViewChild(MatPaginator) paginator: MatPaginator;
  @ViewChild(MatSort) sort: MatSort;

  constructor(
    private userService: UserManagementService,
    private dialog: MatDialog,
  ) {
  }

  ngAfterViewInit() {
    // this.exampleDatabase = new ExampleHttpDatabase(this._httpClient);

    // If the user changes the sort order, reset back to the first page.
    this.sort.sortChange.subscribe(() => (this.paginator.pageIndex = 0));

    merge(this.sort.sortChange, this.paginator.page.pipe(tap(event => this.pageSize = event.pageSize)))
      .pipe(
        startWith({}),
        switchMap(() => {
          this.isLoadingResults = true;
          return this.userService.retrievePage(
            this.paginator.pageIndex,
            this.pageSize,
            this.sort.active ? [`${this.sort.active},${this.sort.direction}`] : [],
          ).pipe(catchError(() => of(null)));
        }),
        map(data => {
          // Flip flag to show that loading has finished.
          this.isLoadingResults = false;
          this.isRateLimitReached = data === null;

          if (data === null) {
            return [];
          }

          // Only refresh the result length if there is new data. In case of rate
          // limit errors, we do not want to reset the paginator to zero, as that
          // would prevent users from re-triggering requests.
          this.resultsLength = data.totalElements!;
          return data.content!;
        }),
      )
      .subscribe(data => (this.data = data));
  }

  openDividersDialog(user: UserDTO) {
    const dialogRef = this.dialog.open(UserDividersDialogComponent, {
      width: '45rem',
      data: { user: user },
    });

    dialogRef.afterClosed().subscribe(result => {
      console.log(`Dialog result: ${result}`);
    });
  }

}
