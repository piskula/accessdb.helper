import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { UserSimpleDTO } from '@cpm/api'
import { UserLevelDisplayComponent } from '@common/components/user-level-display.component.ts/user-level-display.component';

@Component({
  selector: 'app-user-display',
  templateUrl: './user-display.component.html',
  styleUrls: ['./user-display.component.scss'],
})
export class UserDisplayComponent implements OnChanges {

  @Input()
  user: UserSimpleDTO;

  @Input()
  showLevel = false;

  levelTranslation = '';
  levelNr = 0.0;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes.user) {
      this.levelTranslation = UserLevelDisplayComponent.translateRole(this.user.level!!)
      this.levelNr = UserLevelDisplayComponent.extractRoleNr(this.user.level!!)
    }
  }

}
