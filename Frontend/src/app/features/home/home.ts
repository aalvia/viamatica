import { Component, OnInit } from '@angular/core';
import { HomeSummary } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-home',
  standalone: false,
  templateUrl: './home.html',
})
export class Home implements OnInit {
  summary?: HomeSummary;

  constructor(
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {}

  ngOnInit(): void {
    this.api.summary().subscribe({
      next: (summary) => (this.summary = summary),
      error: () => this.notices.error('No se pudo cargar el inicio'),
    });
  }
}
