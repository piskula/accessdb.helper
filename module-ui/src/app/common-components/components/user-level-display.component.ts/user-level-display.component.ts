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
    this.translation = this.userLevel.replace(/([A-Z])/g, ' $1').trim()
    switch (this.userLevel) {
      case UserDTO.LevelEnum.Central:
      case UserDTO.LevelEnum.CpmPfa:
      case UserDTO.LevelEnum.Michael:
        this.value = 10.0;
        break;
      case UserDTO.LevelEnum.Associate:
      case UserDTO.LevelEnum.SeniorDirector:
        this.value = 8.0;
        break;
      case UserDTO.LevelEnum.Director:
      case UserDTO.LevelEnum.ZR:
        this.value = 7.5;
        break;
      case UserDTO.LevelEnum.SeniorManager:
        this.value = 7.0;
        break;
      case UserDTO.LevelEnum.Manager:
      case UserDTO.LevelEnum.ExternalPartner:
      case UserDTO.LevelEnum.Twins:
        this.value = 6.0;
        break;
      case UserDTO.LevelEnum.PersonalConsultant:
        this.value = 5.5;
        break;
      case UserDTO.LevelEnum.SeniorConsultant:
        this.value = 5.0;
        break;
      case UserDTO.LevelEnum.ManagingConsultant:
        this.value = 4.5;
        break;
      case UserDTO.LevelEnum.Consultant:
        this.value = 4.0;
        break;
      case UserDTO.LevelEnum.JuniorLvl2:
        this.value = 2.0;
        break;
      case UserDTO.LevelEnum.JuniorLvl1:
        this.value = 2.0;
        break;
    }
  }


}
