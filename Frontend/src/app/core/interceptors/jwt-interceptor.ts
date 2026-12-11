import { Injectable } from '@angular/core';
import { HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, Observable, throwError } from 'rxjs';
import { SessionService } from '../session.service';

const ENDED_SESSION_CODES = ['AUT_005', 'AUT_006', 'AUT_007'];

@Injectable()
export class JwtInterceptor implements HttpInterceptor {
  constructor(
    private readonly session: SessionService,
    private readonly router: Router,
  ) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const token = this.session.current()?.token;
    let headers = request.headers.set('Accept', 'application/json');
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    return next.handle(request.clone({ headers })).pipe(
      catchError((error: unknown) => {
        if (token && error instanceof HttpErrorResponse && this.endsSession(error)) {
          this.session.clear();
          void this.router.navigate(['/auth/login']);
        }
        return throwError(() => error);
      }),
    );
  }

  private endsSession(error: HttpErrorResponse): boolean {
    return error.status === 401 || ENDED_SESSION_CODES.includes(error.error?.code);
  }
}
