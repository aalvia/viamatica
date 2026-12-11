import { Component, OnInit, signal } from '@angular/core';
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
  readonly summary = signal<HomeSummary | undefined>(undefined);
  readonly loaded = signal(false);
  readonly loadError = signal('');
  role = '';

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
    const summary = this.summary();
    return this.role === 'CLIENTE' && this.loaded() && (!summary || summary.needsContractTurn);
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
        this.summary.set(summary);
        this.loaded.set(true);
        this.loadError.set('');
      },
      error: (error) => {
        const message = error?.error?.message ?? 'No se pudo cargar el inicio';
        this.loaded.set(true);
        this.loadError.set(message);
        this.notices.error(message);
      },
    });
  }
}
