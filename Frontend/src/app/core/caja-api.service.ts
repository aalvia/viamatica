import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { ApiClient } from './api-client';
import {
  BulkResult,
  CashAssignmentItem,
  CashItem,
  ClientItem,
  ContractItem,
  DashboardItem,
  HomeSummary,
  PaymentItem,
  PaymentMethodItem,
  ServiceItem,
  TurnItem,
  UserItem,
} from './models/api-response';

@Injectable({ providedIn: 'root' })
export class CajaApiService {
  constructor(private readonly api: ApiClient) {}

  users(includeInactive = false): Observable<UserItem[]> {
    const query = includeInactive ? '?includeInactive=true' : '';
    return this.api.get<UserItem[]>(`/users${query}`).pipe(map((response) => response.data));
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

  updateUser(id: number, body: unknown): Observable<UserItem> {
    return this.api.put<UserItem>(`/users/${id}`, body).pipe(map((response) => response.data));
  }

  deactivateUser(id: number): Observable<void> {
    return this.api.delete<void>(`/users/${id}`).pipe(map(() => undefined));
  }

  importUsers(file: File): Observable<BulkResult> {
    return this.api.upload<BulkResult>('/users/import', file).pipe(map((response) => response.data));
  }

  clients(includeInactive = false): Observable<ClientItem[]> {
    const query = includeInactive ? '?includeInactive=true' : '';
    return this.api.get<ClientItem[]>(`/clients${query}`).pipe(map((response) => response.data));
  }

  findClient(identification: string): Observable<ClientItem> {
    return this.api
      .get<ClientItem>(`/clients/identification/${identification}`)
      .pipe(map((response) => response.data));
  }

  createClient(body: unknown): Observable<ClientItem> {
    return this.api.post<ClientItem>('/clients', body).pipe(map((response) => response.data));
  }

  updateClient(id: number, body: unknown): Observable<ClientItem> {
    return this.api.put<ClientItem>(`/clients/${id}`, body).pipe(map((response) => response.data));
  }

  client(id: number): Observable<ClientItem> {
    return this.api.get<ClientItem>(`/clients/${id}`).pipe(map((response) => response.data));
  }

  deactivateClient(id: number): Observable<void> {
    return this.api.delete<void>(`/clients/${id}`).pipe(map(() => undefined));
  }

  activateClient(id: number): Observable<ClientItem> {
    return this.api.patch<ClientItem>(`/clients/${id}/activate`, {}).pipe(map((response) => response.data));
  }

  importClients(file: File): Observable<BulkResult> {
    return this.api.upload<BulkResult>('/clients/import', file).pipe(map((response) => response.data));
  }

  cashes(): Observable<CashItem[]> {
    return this.api.get<CashItem[]>('/cashes').pipe(map((response) => response.data));
  }

  myCashes(): Observable<CashAssignmentItem[]> {
    return this.api.get<CashAssignmentItem[]>('/cashes/mine').pipe(map((response) => response.data));
  }

  cashiersOf(cashId: number): Observable<CashAssignmentItem[]> {
    return this.api
      .get<CashAssignmentItem[]>(`/cashes/${cashId}/cashiers`)
      .pipe(map((response) => response.data));
  }

  assignCashier(cashId: number, userId: number): Observable<unknown> {
    return this.api.post(`/cashes/${cashId}/cashiers/${userId}`, {}).pipe(map((response) => response.data));
  }

  unassignCashier(cashId: number, userId: number): Observable<void> {
    return this.api.delete<void>(`/cashes/${cashId}/cashiers/${userId}`).pipe(map(() => undefined));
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

  changeService(contractId: number, newServiceId: number): Observable<ContractItem> {
    return this.api
      .post<ContractItem>(`/contracts/${contractId}/service`, { newServiceId })
      .pipe(map((response) => response.data));
  }

  changePaymentMethod(contractId: number, paymentMethodId: number): Observable<ContractItem> {
    return this.api
      .post<ContractItem>(`/contracts/${contractId}/payment-method`, { paymentMethodId })
      .pipe(map((response) => response.data));
  }

  cancelContract(contractId: number): Observable<ContractItem> {
    return this.api.post<ContractItem>(`/contracts/${contractId}/cancel`, {}).pipe(map((response) => response.data));
  }

  paymentMethods(): Observable<PaymentMethodItem[]> {
    return this.api.get<PaymentMethodItem[]>('/payment-methods').pipe(map((response) => response.data));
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

  clientTurns(clientId: number): Observable<TurnItem[]> {
    return this.api.get<TurnItem[]>(`/turns/client/${clientId}`).pipe(map((response) => response.data));
  }

  takeTurn(turnId: number): Observable<TurnItem> {
    return this.api.post<TurnItem>(`/turns/${turnId}/take`, {}).pipe(map((response) => response.data));
  }

  generateTurn(attentionTypeId: number): Observable<TurnItem> {
    return this.api.post<TurnItem>('/turns', { attentionTypeId }).pipe(map((response) => response.data));
  }

  assignTurn(turnId: number, cashId: number): Observable<TurnItem> {
    return this.api.patch<TurnItem>(`/turns/${turnId}/assign`, { cashId }).pipe(map((response) => response.data));
  }

  attendTurn(turnId: number, clientId: number): Observable<TurnItem> {
    return this.api
      .post<TurnItem>(`/turns/${turnId}/attention`, { clientId })
      .pipe(map((response) => response.data));
  }

  advanceAttention(attentionId: number, status: string): Observable<TurnItem> {
    return this.api
      .patch<TurnItem>(`/turns/attentions/${attentionId}/status/${status}`, {})
      .pipe(map((response) => response.data));
  }

  dashboard(from?: string, to?: string): Observable<DashboardItem> {
    const query = from && to ? `?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}` : '';
    return this.api.get<DashboardItem>(`/dashboard${query}`).pipe(map((response) => response.data));
  }

  summary(): Observable<HomeSummary> {
    return this.api.get<HomeSummary>('/dashboard/summary').pipe(map((response) => response.data));
  }
}
