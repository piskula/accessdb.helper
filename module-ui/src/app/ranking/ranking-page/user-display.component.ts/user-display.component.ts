import { Component, Input } from '@angular/core';
import { UserSimpleDTO } from '@cpm/api'

@Component({
  selector: 'app-user-display',
  templateUrl: './user-display.component.html',
  styleUrls: ['./user-display.component.scss'],
})
export class UserDisplayComponent {

  @Input()
  user: UserSimpleDTO;

}
