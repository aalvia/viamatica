import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Layout } from './layout/layout';
import { LoadingSpinner } from './loading-spinner/loading-spinner';
import { Notification } from './notification/notification';

@NgModule({
  declarations: [Layout, LoadingSpinner, Notification],
  imports: [CommonModule, RouterModule],
  exports: [Layout, LoadingSpinner, Notification],
})
export class SharedModule {}
