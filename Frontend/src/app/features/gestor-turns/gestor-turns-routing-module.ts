import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { GestorTurns } from './gestor-turns';

const routes: Routes = [{ path: '', component: GestorTurns }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class GestorTurnsRoutingModule {}
