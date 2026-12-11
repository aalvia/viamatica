import { Injectable } from '@angular/core';
import { finalize, map, Observable, tap } from 'rxjs';
import { ApiClient } from './api-client';
import { LoginResponse, MenuOption } from './models/api-response';
import { SessionService } from './session.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(
    private readonly api: ApiClient,
    private readonly session: SessionService,
  ) {}

  login(username: string, password: string): Observable<LoginResponse> {
    return this.api.post<LoginResponse>('/auth/login', { username, password }).pipe(
      tap((response) =>
        this.session.save({
          token: response.data.token,
          username: response.data.username,
          role: response.data.role,
        }),
      ),
      map((response) => response.data),
    );
  }

  recover(username: string): Observable<string> {
    return this.api
      .post<{ resetToken: string; expiresInMinutes: number }>('/auth/password-recovery', { username })
      .pipe(map((response) => response.data.resetToken));
  }

  reset(resetToken: string, password: string): Observable<void> {
    return this.api.post<void>('/auth/password-reset', { resetToken, password }).pipe(map(() => undefined));
  }

  register(body: unknown): Observable<unknown> {
    return this.api.post('/auth/register', body).pipe(map((response) => response.data));
  }

  requestContractTurn(username: string, password: string): Observable<{ turn: { description: string } }> {
    return this.api
      .post<{ turn: { description: string } }>('/auth/register/turn', { username, password })
      .pipe(map((response) => response.data));
  }

  requestOwnContractTurn(): Observable<unknown> {
    return this.api.post('/auth/contract-turn', {}).pipe(map((response) => response.data));
  }

  menu(): Observable<MenuOption[]> {
    return this.api.get<MenuOption[]>('/auth/menu').pipe(map((response) => response.data));
  }

  logout(): Observable<void> {
    return this.api.post<void>('/auth/logout', {}).pipe(
      map(() => undefined),
      finalize(() => this.session.clear()),
    );
  }
}
