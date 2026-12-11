import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree } from '@angular/router';
import { SessionService } from '../session.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(
    private readonly session: SessionService,
    private readonly router: Router,
  ) {}

  canActivate(): boolean | UrlTree {
    if (this.session.current()) {
      return true;
    }
    return this.router.createUrlTree(['/auth/login']);
  }
}
