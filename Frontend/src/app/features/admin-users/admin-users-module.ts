import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { AdminUsersRoutingModule } from './admin-users-routing-module';
import { AdminUsers } from './admin-users';

@NgModule({
  declarations: [AdminUsers],
  imports: [CommonModule, ReactiveFormsModule, AdminUsersRoutingModule],
})
export class AdminUsersModule {}
