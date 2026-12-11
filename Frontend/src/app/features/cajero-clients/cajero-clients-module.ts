import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { CajeroClientsRoutingModule } from './cajero-clients-routing-module';
import { CajeroClients } from './cajero-clients';

@NgModule({
  declarations: [CajeroClients],
  imports: [CommonModule, ReactiveFormsModule, CajeroClientsRoutingModule],
})
export class CajeroClientsModule {}
