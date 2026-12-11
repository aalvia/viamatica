import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router, UrlTree } from '@angular/router';
import { SessionService } from '../session.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(
    private readonly session: SessionService,
    private readonly router: Router,
  ) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    const roles = (route.data['roles'] as string[] | undefined) ?? [];
    const current = this.session.current();
    if (!current) {
      return this.router.createUrlTree(['/auth/login']);
    }
    if (roles.length === 0 || roles.includes(current.role)) {
      return true;
    }
    return this.router.createUrlTree(['/home']);
  }
}
