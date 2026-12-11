import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { ApplicationRef, Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

@Injectable()
export class ViewRefreshInterceptor implements HttpInterceptor {
  constructor(private readonly application: ApplicationRef) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(request).pipe(tap({ next: () => this.schedule(), error: () => this.schedule() }));
  }

  private schedule(): void {
    queueMicrotask(() => {
      for (const view of this.application.components) {
        view.changeDetectorRef.detectChanges();
      }
    });
  }
}
