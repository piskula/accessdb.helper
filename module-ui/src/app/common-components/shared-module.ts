import { NgModule} from "@angular/core";

import { CommonModule } from "@angular/common";
import { MaterialModule } from "@common/material-module";

import { BaseComponent } from '@common/components/base-component/base.component';
import { UserDisplayComponent } from "@common/components/user-display.component.ts/user-display.component";
import { UserLevelDisplayComponent } from "@common/components/user-level-display.component.ts/user-level-display.component";
import { AutofocusDirective } from "@common/components/autofocus.directive";

const declarations = [
  BaseComponent,
  UserDisplayComponent,
  UserLevelDisplayComponent,
  AutofocusDirective,
]

const modules = [
  MaterialModule,
  CommonModule,
];

@NgModule({
  declarations: [
    declarations
  ],
  imports: [
    modules,
  ],
  exports: [
    modules,
    declarations,
  ],
  providers: [
  ],
})
export class SharedModule {
}
