import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { GestorTurnsRoutingModule } from './gestor-turns-routing-module';
import { GestorTurns } from './gestor-turns';

@NgModule({
  declarations: [GestorTurns],
  imports: [CommonModule, ReactiveFormsModule, GestorTurnsRoutingModule],
})
export class GestorTurnsModule {}
