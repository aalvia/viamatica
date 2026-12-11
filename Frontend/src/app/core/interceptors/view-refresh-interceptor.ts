import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { ApplicationRef, Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

@Injectable()
export class ViewRefreshInterceptor implements HttpInterceptor {
  constructor(private readonly application: ApplicationRef) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(request).pipe(tap({ next: () => this.refresh(), error: () => this.refresh() }));
  }

  private refresh(): void {
    for (const view of this.application.components) {
      view.changeDetectorRef.markForCheck();
    }
  }
}
