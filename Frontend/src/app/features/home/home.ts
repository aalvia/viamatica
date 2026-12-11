import { Component, OnInit } from '@angular/core';
import { HomeSummary } from '../../core/models/api-response';
import { AuthService } from '../../core/auth.service';
import { CajaApiService } from '../../core/caja-api.service';
import { SessionService } from '../../core/session.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-home',
  standalone: false,
  templateUrl: './home.html',
})
export class Home implements OnInit {
  summary?: HomeSummary;
  role = '';
  loaded = false;
  loadError = '';

  constructor(
    private readonly api: CajaApiService,
    private readonly auth: AuthService,
    private readonly session: SessionService,
    private readonly notices: NotificationService,
  ) {}

  ngOnInit(): void {
    this.role = this.session.current()?.role ?? '';
    this.load();
  }

  turnsLabel(): string {
    if (this.role === 'GESTOR') {
      return 'Turnos que asignaste hoy a los cajeros';
    }
    if (this.role === 'ADMINISTRADOR') {
      return 'Total de turnos de hoy';
    }
    if (this.role === 'CAJERO') {
      return 'Turnos atendidos hoy';
    }
    return 'Tus turnos';
  }

  showContractTurn(): boolean {
    return this.role === 'CLIENTE' && this.loaded && (!this.summary || this.summary.needsContractTurn);
  }

  requestTurn(): void {
    this.auth.requestOwnContractTurn().subscribe({
      next: () => {
        this.notices.success('Turno de contratación solicitado');
        this.load();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo solicitar el turno'),
    });
  }

  private load(): void {
    this.api.summary().subscribe({
      next: (summary) => {
        this.summary = summary;
        this.loaded = true;
        this.loadError = '';
      },
      error: (error) => {
        this.loaded = true;
        this.loadError = error?.error?.message ?? 'No se pudo cargar el inicio';
        this.notices.error(this.loadError);
      },
    });
  }
}
