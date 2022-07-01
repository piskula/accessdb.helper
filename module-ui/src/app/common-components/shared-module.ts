import { NgModule} from "@angular/core";

import { CommonModule } from "@angular/common";
import { MaterialModule } from "@common/material-module";

import { UserDisplayComponent } from "@common/components/user-display.component.ts/user-display.component";
import { AutofocusDirective } from "@common/components/autofocus.directive";

const declarations = [
  UserDisplayComponent,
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
