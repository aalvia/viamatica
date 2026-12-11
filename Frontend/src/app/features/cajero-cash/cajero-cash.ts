import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CashItem, ClientItem, ContractItem, PaymentMethodItem, ServiceItem, TurnItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { fieldError, identificationValidators } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-cajero-cash',
  standalone: false,
  templateUrl: './cajero-cash.html',
})
export class CajeroCash implements OnInit {
  cashes: CashItem[] = [];
  services: ServiceItem[] = [];
  methods: PaymentMethodItem[] = [];
  turns: TurnItem[] = [];
  contracts: ContractItem[] = [];
  client?: ClientItem;
  readonly sessionForm: FormGroup;
  readonly searchForm: FormGroup;
  readonly contractForm: FormGroup;
  readonly paymentForm: FormGroup;
  readonly changeServiceForm: FormGroup;
  readonly changePaymentForm: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
    private readonly view: ChangeDetectorRef,
  ) {
    this.sessionForm = formBuilder.nonNullable.group({ cashId: [null, Validators.required] });
    this.searchForm = formBuilder.nonNullable.group({ identification: ['', identificationValidators] });
    this.contractForm = formBuilder.nonNullable.group({
      serviceId: [null, Validators.required],
      paymentMethodId: [null, Validators.required],
    });
    this.paymentForm = formBuilder.nonNullable.group({
      contractId: [null, Validators.required],
      amount: [null, [Validators.required, Validators.min(0.01)]],
    });
    this.changeServiceForm = formBuilder.nonNullable.group({
      contractId: [null, Validators.required],
      newServiceId: [null, Validators.required],
    });
    this.changePaymentForm = formBuilder.nonNullable.group({
      contractId: [null, Validators.required],
      paymentMethodId: [null, Validators.required],
    });
  }

  ngOnInit(): void {
    this.api.cashes().subscribe({ next: (cashes) => this.assign(() => (this.cashes = cashes)) });
    this.api.services().subscribe({ next: (services) => this.assign(() => (this.services = services)) });
    this.api.paymentMethods().subscribe({ next: (methods) => this.assign(() => (this.methods = methods)) });
    this.api.turns().subscribe({ next: (turns) => this.assign(() => (this.turns = turns)) });
  }

  error(form: FormGroup, name: string): string | null {
    return fieldError(form, name);
  }

  open(): void {
    if (this.sessionForm.invalid) {
      this.sessionForm.markAllAsTouched();
      this.notices.error('Elige la caja antes de abrir la sesión');
      return;
    }
    this.api.openSession(Number(this.sessionForm.getRawValue().cashId)).subscribe({
      next: () => this.notices.success('Sesión de caja abierta'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo abrir la caja'),
    });
  }

  close(): void {
    if (this.sessionForm.invalid) {
      this.sessionForm.markAllAsTouched();
      return;
    }
    this.api.closeSession(Number(this.sessionForm.getRawValue().cashId)).subscribe({
      next: () => this.notices.success('Sesión de caja cerrada'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cerrar la caja'),
    });
  }

  search(): void {
    if (this.searchForm.invalid) {
      this.searchForm.markAllAsTouched();
      this.notices.error('La identificación no cumple el formato');
      return;
    }
    this.api.findClient(this.searchForm.getRawValue().identification).subscribe({
      next: (client) => {
        this.client = client;
        this.view.markForCheck();
        this.notices.success('Cliente encontrado');
        this.loadContracts();
      },
      error: () => this.notices.error('Cliente no encontrado'),
    });
  }

  contract(): void {
    if (!this.client || this.contractForm.invalid) {
      this.contractForm.markAllAsTouched();
      this.notices.error('Busca un cliente y completa el contrato');
      return;
    }
    const value = this.contractForm.getRawValue();
    this.api
      .createContract({
        clientId: this.client.id,
        serviceId: Number(value.serviceId),
        paymentMethodId: Number(value.paymentMethodId),
        startAt: new Date().toISOString(),
        endAt: null,
      })
      .subscribe({
        next: () => {
          this.notices.success('Servicio contratado');
          this.loadContracts();
        },
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo contratar'),
      });
  }

  pay(): void {
    if (!this.client || this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    const value = this.paymentForm.getRawValue();
    this.api
      .createPayment({
        clientId: this.client.id,
        contractId: Number(value.contractId),
        amount: Number(value.amount),
      })
      .subscribe({
        next: () => this.notices.success('Pago registrado'),
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo registrar el pago'),
      });
  }

  changeService(): void {
    if (this.changeServiceForm.invalid) {
      this.changeServiceForm.markAllAsTouched();
      return;
    }
    const value = this.changeServiceForm.getRawValue();
    this.api.changeService(Number(value.contractId), Number(value.newServiceId)).subscribe({
      next: () => {
        this.notices.success('Servicio sustituido. La fecha fin se mantiene');
        this.loadContracts();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cambiar el servicio'),
    });
  }

  changePayment(): void {
    if (this.changePaymentForm.invalid) {
      this.changePaymentForm.markAllAsTouched();
      return;
    }
    const value = this.changePaymentForm.getRawValue();
    this.api.changePaymentMethod(Number(value.contractId), Number(value.paymentMethodId)).subscribe({
      next: () => this.notices.success('Forma de pago actualizada'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cambiar la forma de pago'),
    });
  }

  cancel(contractId: number): void {
    this.api.cancelContract(contractId).subscribe({
      next: () => {
        this.notices.success('Contrato cancelado');
        this.loadContracts();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cancelar'),
    });
  }

  advance(attentionId: number | null, status: string): void {
    if (!attentionId) {
      this.notices.error('Este turno todavía no tiene una atención');
      return;
    }
    this.api.advanceAttention(attentionId, status).subscribe({
      next: () => this.notices.success('Turno actualizado'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo actualizar el turno'),
    });
  }

  private loadContracts(): void {
    if (!this.client) {
      return;
    }
    this.api.contracts(this.client.id).subscribe({
      next: (contracts) => {
        this.contracts = contracts;
        this.view.markForCheck();
      },
    });
  }

  private assign(update: () => void): void {
    update();
    this.view.markForCheck();
  }
}
