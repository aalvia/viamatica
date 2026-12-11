import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CajeroClients } from './cajero-clients';

const routes: Routes = [{ path: '', component: CajeroClients }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CajeroClientsRoutingModule {}
