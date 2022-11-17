import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { UserDTO } from '@cpm/api'

@Component({
  selector: 'app-user-level-display',
  templateUrl: './user-level-display.component.html',
  styleUrls: ['./user-level-display.component.scss'],
})
export class UserLevelDisplayComponent implements OnChanges {

  translation = '';
  value = 0.0;

  @Input()
  userLevel: UserDTO.LevelEnum;

  ngOnChanges(changes: SimpleChanges): void {
    this.translation = UserLevelDisplayComponent.translateRole(this.userLevel)
    this.value = UserLevelDisplayComponent.extractRoleNr(this.userLevel)
  }

  static translateRole(role: UserDTO.LevelEnum): string {
    return role.replace(/([A-Z])/g, ' $1').trim();
  }

  static extractRoleNr(role: UserDTO.LevelEnum): number {
    switch (role) {
      case UserDTO.LevelEnum.Central:
      case UserDTO.LevelEnum.CpmPfa:
      case UserDTO.LevelEnum.Michael:
        return 10.0;
      case UserDTO.LevelEnum.Associate:
      case UserDTO.LevelEnum.SeniorDirector:
        return 8.0;
      case UserDTO.LevelEnum.Director:
      case UserDTO.LevelEnum.ZR:
        return 7.5;
      case UserDTO.LevelEnum.SeniorManager:
        return 7.0;
      case UserDTO.LevelEnum.Manager:
      case UserDTO.LevelEnum.ExternalPartner:
      case UserDTO.LevelEnum.Twins:
        return 6.0;
      case UserDTO.LevelEnum.PersonalConsultant:
        return 5.5;
      case UserDTO.LevelEnum.SeniorConsultant:
        return 5.0;
      case UserDTO.LevelEnum.ManagingConsultant:
        return 4.5;
      case UserDTO.LevelEnum.Consultant:
        return 4.0;
      case UserDTO.LevelEnum.JuniorLvl2:
        return 2.0;
      case UserDTO.LevelEnum.JuniorLvl1:
        return 1.0;
      default:
        return 0.0;
    }
  }

}
