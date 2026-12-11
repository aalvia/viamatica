import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { CajeroCashRoutingModule } from './cajero-cash-routing-module';
import { CajeroCash } from './cajero-cash';

@NgModule({
  declarations: [CajeroCash],
  imports: [CommonModule, ReactiveFormsModule, CajeroCashRoutingModule],
})
export class CajeroCashModule {}
