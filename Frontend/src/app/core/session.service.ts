import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Session } from './models/api-response';

const STORAGE_KEY = 'viamatica.session';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly state = new BehaviorSubject<Session | null>(this.read());
  readonly session$ = this.state.asObservable();

  current(): Session | null {
    return this.state.value;
  }

  save(session: Session): void {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    this.state.next(session);
  }

  clear(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.state.next(null);
  }

  private read(): Session | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as Session;
    } catch {
      return null;
    }
  }
}
