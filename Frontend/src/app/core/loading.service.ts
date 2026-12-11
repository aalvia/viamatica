import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class LoadingService {
  private pending = 0;
  readonly visible$ = new BehaviorSubject<boolean>(false);

  show(): void {
    this.pending += 1;
    this.visible$.next(this.pending > 0);
  }

  hide(): void {
    this.pending = Math.max(0, this.pending - 1);
    this.visible$.next(this.pending > 0);
  }
}
