import { Component, OnInit } from '@angular/core';
import { DashboardItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  data?: DashboardItem;

  constructor(
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(from?: string, to?: string): void {
    const start = from ? new Date(from).toISOString() : undefined;
    const end = to ? new Date(to).toISOString() : undefined;
    this.api.dashboard(start, end).subscribe({
      next: (data) => (this.data = data),
      error: () => this.notices.error('No se pudieron cargar los indicadores'),
    });
  }
}
