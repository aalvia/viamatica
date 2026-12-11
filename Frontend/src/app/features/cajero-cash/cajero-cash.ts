import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { TurnItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-cajero-cash',
  standalone: false,
  templateUrl: './cajero-cash.html',
})
export class CajeroCash implements OnInit {
  turns: TurnItem[] = [];
  readonly sessionForm;
  readonly contractForm;
  readonly paymentForm;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {
    this.sessionForm = formBuilder.nonNullable.group({ cashId: [1, Validators.required] });
    this.contractForm = formBuilder.nonNullable.group({
      clientId: [0, Validators.required],
      serviceId: [1, Validators.required],
      paymentMethodId: [1, Validators.required],
    });
    this.paymentForm = formBuilder.nonNullable.group({
      clientId: [0, Validators.required],
      contractId: [0, Validators.required],
      amount: [0, Validators.required],
    });
  }

  ngOnInit(): void {
    this.api.turns().subscribe({ next: (turns) => (this.turns = turns) });
  }

  open(): void {
    this.api.openSession(Number(this.sessionForm.getRawValue().cashId)).subscribe({
      next: () => this.notices.success('Sesión de caja abierta'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo abrir la caja'),
    });
  }

  close(): void {
    this.api.closeSession(Number(this.sessionForm.getRawValue().cashId)).subscribe({
      next: () => this.notices.success('Sesión de caja cerrada'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cerrar la caja'),
    });
  }

  contract(): void {
    const value = this.contractForm.getRawValue();
    this.api
      .createContract({
        clientId: Number(value.clientId),
        serviceId: Number(value.serviceId),
        paymentMethodId: Number(value.paymentMethodId),
        startAt: new Date().toISOString(),
        endAt: null,
      })
      .subscribe({
        next: () => this.notices.success('Contrato registrado'),
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo contratar'),
      });
  }

  pay(): void {
    const value = this.paymentForm.getRawValue();
    this.api
      .createPayment({
        clientId: Number(value.clientId),
        contractId: Number(value.contractId),
        amount: Number(value.amount),
      })
      .subscribe({
        next: () => this.notices.success('Pago registrado'),
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo registrar el pago'),
      });
  }
}
