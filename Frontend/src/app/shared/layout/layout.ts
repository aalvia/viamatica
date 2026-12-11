import { Component, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { MenuOption, Session } from '../../core/models/api-response';
import { SessionService } from '../../core/session.service';
import { NotificationService } from '../notification.service';

@Component({
  selector: 'app-layout',
  standalone: false,
  templateUrl: './layout.html',
  styleUrl: './layout.scss',
})
export class Layout implements OnInit {
  readonly menu = signal<MenuOption[]>([]);
  readonly session = signal<Session | null>(null);

  constructor(
    private readonly auth: AuthService,
    private readonly sessions: SessionService,
    private readonly router: Router,
    private readonly notices: NotificationService,
  ) {}

  ngOnInit(): void {
    this.session.set(this.sessions.current());
    this.auth.menu().subscribe({
      next: (menu) => this.menu.set(menu),
      error: () => this.notices.error('No se pudo cargar el menú'),
    });
  }

  logout(): void {
    this.auth.logout().subscribe({
      complete: () => this.leave(),
      error: () => this.leave(),
    });
  }

  private leave(): void {
    void this.router.navigate(['/auth/login']);
  }
}
