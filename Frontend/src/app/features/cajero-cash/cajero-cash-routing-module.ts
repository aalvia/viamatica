import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CajeroCash } from './cajero-cash';

const routes: Routes = [{ path: '', component: CajeroCash }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CajeroCashRoutingModule {}
