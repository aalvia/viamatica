import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { ApiClient } from './api-client';
import {
  CashItem,
  ClientItem,
  ContractItem,
  DashboardItem,
  HomeSummary,
  PaymentItem,
  ServiceItem,
  TurnItem,
  UserItem,
} from './models/api-response';

@Injectable({ providedIn: 'root' })
export class CajaApiService {
  constructor(private readonly api: ApiClient) {}

  users(): Observable<UserItem[]> {
    return this.api.get<UserItem[]>('/users').pipe(map((response) => response.data));
  }

  pendingUsers(): Observable<UserItem[]> {
    return this.api.get<UserItem[]>('/users/pending').pipe(map((response) => response.data));
  }

  createUser(body: unknown): Observable<UserItem> {
    return this.api.post<UserItem>('/users', body).pipe(map((response) => response.data));
  }

  approveUser(id: number): Observable<UserItem> {
    return this.api.patch<UserItem>(`/users/${id}/approve`, {}).pipe(map((response) => response.data));
  }

  clients(): Observable<ClientItem[]> {
    return this.api.get<ClientItem[]>('/clients').pipe(map((response) => response.data));
  }

  findClient(identification: string): Observable<ClientItem> {
    return this.api
      .get<ClientItem>(`/clients/identification/${identification}`)
      .pipe(map((response) => response.data));
  }

  createClient(body: unknown): Observable<ClientItem> {
    return this.api.post<ClientItem>('/clients', body).pipe(map((response) => response.data));
  }

  cashes(): Observable<CashItem[]> {
    return this.api.get<CashItem[]>('/cashes').pipe(map((response) => response.data));
  }

  assignCashier(cashId: number, userId: number): Observable<unknown> {
    return this.api.post(`/cashes/${cashId}/cashiers/${userId}`, {}).pipe(map((response) => response.data));
  }

  openSession(cashId: number): Observable<unknown> {
    return this.api.post(`/cashes/${cashId}/session`, {}).pipe(map((response) => response.data));
  }

  closeSession(cashId: number): Observable<unknown> {
    return this.api.delete(`/cashes/${cashId}/session`).pipe(map((response) => response.data));
  }

  services(): Observable<ServiceItem[]> {
    return this.api.get<ServiceItem[]>('/services').pipe(map((response) => response.data));
  }

  contracts(clientId: number): Observable<ContractItem[]> {
    return this.api.get<ContractItem[]>(`/contracts/client/${clientId}`).pipe(map((response) => response.data));
  }

  createContract(body: unknown): Observable<ContractItem> {
    return this.api.post<ContractItem>('/contracts', body).pipe(map((response) => response.data));
  }

  payments(clientId: number): Observable<PaymentItem[]> {
    return this.api.get<PaymentItem[]>(`/payments/client/${clientId}`).pipe(map((response) => response.data));
  }

  createPayment(body: unknown): Observable<PaymentItem> {
    return this.api.post<PaymentItem>('/payments', body).pipe(map((response) => response.data));
  }

  turns(): Observable<TurnItem[]> {
    return this.api.get<TurnItem[]>('/turns').pipe(map((response) => response.data));
  }

  generateTurn(attentionTypeId: number): Observable<TurnItem> {
    return this.api.post<TurnItem>('/turns', { attentionTypeId }).pipe(map((response) => response.data));
  }

  assignTurn(turnId: number, cashId: number): Observable<TurnItem> {
    return this.api.patch<TurnItem>(`/turns/${turnId}/assign`, { cashId }).pipe(map((response) => response.data));
  }

  dashboard(from?: string, to?: string): Observable<DashboardItem> {
    const query = from && to ? `?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}` : '';
    return this.api.get<DashboardItem>(`/dashboard${query}`).pipe(map((response) => response.data));
  }

  summary(): Observable<HomeSummary> {
    return this.api.get<HomeSummary>('/dashboard/summary').pipe(map((response) => response.data));
  }
}
