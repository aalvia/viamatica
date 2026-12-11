import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Notice {
  type: 'success' | 'error';
  message: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly notice$ = new BehaviorSubject<Notice | null>(null);
  private timer?: ReturnType<typeof setTimeout>;

  success(message: string): void {
    this.publish({ type: 'success', message });
  }

  error(message: string): void {
    this.publish({ type: 'error', message });
  }

  private publish(notice: Notice): void {
    this.notice$.next(notice);
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.notice$.next(null), 4000);
  }
}
