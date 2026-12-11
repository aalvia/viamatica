import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { attentionStatusLabel, attentionTypeLabel } from '../../core/attention';
import { CajaApiService } from '../../core/caja-api.service';
import { fieldError, identificationValidators } from '../../core/form-rules';
import {
  CashAssignmentItem,
  CashItem,
  ClientItem,
  ContractItem,
  PaymentMethodItem,
  ServiceItem,
  TurnItem,
} from '../../core/models/api-response';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-cajero-cash',
  standalone: false,
  templateUrl: './cajero-cash.html',
})
export class CajeroCash implements OnInit {
  cashes: CashItem[] = [];
  assignments: CashAssignmentItem[] = [];
  services: ServiceItem[] = [];
  methods: PaymentMethodItem[] = [];
  turns: TurnItem[] = [];
  clientTurns: TurnItem[] = [];
  contracts: ContractItem[] = [];
  client?: ClientItem;
  readonly typeLabel = attentionTypeLabel;
  readonly statusLabel = attentionStatusLabel;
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
    this.paymentForm.controls['contractId'].valueChanges.subscribe((contractId) => this.suggestAmount(contractId));
  }

  ngOnInit(): void {
    this.api.cashes().subscribe({ next: (cashes) => this.assign(() => (this.cashes = cashes)) });
    this.api.services().subscribe({ next: (services) => this.assign(() => (this.services = services)) });
    this.api.paymentMethods().subscribe({
      next: (methods) => this.assign(() => (this.methods = methods ?? [])),
      error: () => this.notices.error('No se pudieron cargar las formas de pago'),
    });
    this.loadAssignments();
    this.loadTurns();
  }

  get operating(): CashAssignmentItem | undefined {
    return this.assignments.find((assignment) => assignment.sessionActive);
  }

  get myCashes(): CashItem[] {
    return this.assignments.map((assignment) => {
      const cash = this.cashes.find((item) => item.id === assignment.cashId);
      return cash ?? { id: assignment.cashId, description: `Caja ${assignment.cashId}`, active: true };
    });
  }

  get pendingClientTurns(): TurnItem[] {
    return this.clientTurns.filter((turn) => turn.status === 'SOL' || turn.status === 'CUR');
  }

  get visibleTurns(): TurnItem[] {
    const operating = this.operating;
    const mine = new Set(this.assignments.map((assignment) => assignment.cashId));
    return this.turns.filter((turn) => {
      if (this.client && turn.clientId === this.client.id) {
        return true;
      }
      if (turn.cashId == null) {
        return true;
      }
      return mine.has(turn.cashId) || (operating != null && turn.cashId === operating.cashId);
    });
  }

  canStart(turn: TurnItem): boolean {
    return this.operating != null && turn.status === 'SOL' && (turn.cashId == null || turn.cashId === this.operating.cashId);
  }

  turnHint(turn: TurnItem): string {
    if (turn.cashId == null) {
      return 'El gestor debe asignar este turno a una caja';
    }
    if (this.operating == null) {
      return `${this.cashName(turn.cashId)} · abre sesión en esa caja para atenderlo`;
    }
    if (turn.cashId !== this.operating.cashId) {
      return `Asignado a ${this.cashName(turn.cashId)}`;
    }
    return this.statusLabel(turn.status);
  }

  get currentContracts(): ContractItem[] {
    return this.contracts.filter((contract) => contract.status === 'VIG' || contract.status === 'REN');
  }

  get vigenteContracts(): ContractItem[] {
    return this.contracts.filter((contract) => contract.status === 'VIG');
  }

  error(form: FormGroup, name: string): string | null {
    return fieldError(form, name);
  }

  cashName(cashId: number | null): string {
    return this.cashes.find((cash) => cash.id === cashId)?.description ?? `Caja ${cashId}`;
  }

  serviceName(serviceId: number): string {
    const service = this.services.find((item) => item.id === serviceId);
    return service ? `${service.name} · ${service.speedMbps} Mbps` : `Servicio ${serviceId}`;
  }

  methodName(methodId: number): string {
    return this.methods.find((method) => method.id === methodId)?.description ?? `Forma de pago ${methodId}`;
  }

  contractLabel(contract: ContractItem): string {
    return `#${contract.id} · ${this.serviceName(contract.serviceId)} · ${contract.status}`;
  }

  open(): void {
    if (this.sessionForm.invalid) {
      this.sessionForm.markAllAsTouched();
      this.notices.error('Elige la caja antes de abrir la sesión');
      return;
    }
    const cashId = Number(this.sessionForm.getRawValue().cashId);
    if (!this.assignments.some((assignment) => assignment.cashId === cashId)) {
      this.notices.error('El gestor debe asignarte a esa caja antes de abrir sesión');
      return;
    }
    this.api.openSession(cashId).subscribe({
      next: () => {
        this.notices.success('Sesión de caja abierta');
        this.loadAssignments();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo abrir la caja'),
    });
  }

  close(): void {
    const operating = this.operating;
    if (!operating) {
      this.notices.error('No tienes una sesión de caja abierta');
      return;
    }
    this.api.closeSession(operating.cashId).subscribe({
      next: () => {
        this.notices.success('Sesión de caja cerrada');
        this.loadAssignments();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cerrar la caja'),
    });
  }

  refresh(): void {
    this.loadAssignments();
    this.loadTurns();
  }

  search(): void {
    if (this.searchForm.invalid) {
      this.searchForm.markAllAsTouched();
      this.notices.error('La identificación no cumple el formato');
      return;
    }
    this.api.findClient(this.searchForm.getRawValue().identification).subscribe({
      next: (client) => {
        this.select(client);
        this.notices.success('Cliente encontrado');
      },
      error: () => this.notices.error('Cliente no encontrado. Regístralo en Clientes'),
    });
  }

  attend(turn: TurnItem): void {
    if (!this.client) {
      this.notices.error('Busca al cliente por su identificación antes de atender el turno');
      return;
    }
    this.api.attendTurn(turn.id, this.client.id).subscribe({
      next: () => {
        this.notices.success(`Atendiendo el turno ${turn.description}`);
        this.loadTurns();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo atender el turno'),
    });
  }

  take(turn: TurnItem): void {
    if (!this.operating) {
      this.notices.error('Abre la sesión de tu caja antes de atender el turno');
      return;
    }
    this.api.takeTurn(turn.id).subscribe({
      next: () => {
        this.notices.success(`Atendiendo el turno ${turn.description}`);
        this.loadTurns();
        this.loadClientTurns();
      },
      error: (error) => {
        if (this.client && !turn.attentionId) {
          this.attend(turn);
          return;
        }
        this.notices.error(error?.error?.message ?? 'No se pudo atender el turno');
      },
    });
  }

  start(turn: TurnItem): void {
    this.take(turn);
  }

  finish(turn: TurnItem): void {
    this.advance(turn, 'FIN', () => this.notices.success(`Turno ${turn.description} finalizado`));
  }

  showClient(turn: TurnItem): void {
    if (!turn.clientId) {
      return;
    }
    this.api.client(turn.clientId).subscribe({
      next: (client) => this.select(client),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cargar el cliente'),
    });
  }

  contract(): void {
    if (!this.client || this.contractForm.invalid) {
      this.contractForm.markAllAsTouched();
      this.notices.error('Busca un cliente y elige el servicio y la forma de pago');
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
          this.contractForm.reset();
          this.loadContracts();
        },
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo contratar'),
      });
  }

  pay(): void {
    if (!this.client || this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      this.notices.error('Elige el contrato e ingresa un monto mayor a cero');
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
        next: () => {
          this.notices.success('Pago registrado');
          this.paymentForm.reset();
        },
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo registrar el pago'),
      });
  }

  changeService(): void {
    if (this.changeServiceForm.invalid) {
      this.changeServiceForm.markAllAsTouched();
      this.notices.error('Elige el contrato vigente y el nuevo servicio');
      return;
    }
    const value = this.changeServiceForm.getRawValue();
    this.api.changeService(Number(value.contractId), Number(value.newServiceId)).subscribe({
      next: () => {
        this.notices.success('Servicio sustituido. La fecha fin se mantiene');
        this.changeServiceForm.reset();
        this.loadContracts();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cambiar el servicio'),
    });
  }

  changePayment(): void {
    if (this.changePaymentForm.invalid) {
      this.changePaymentForm.markAllAsTouched();
      this.notices.error('Elige el contrato y la nueva forma de pago');
      return;
    }
    const value = this.changePaymentForm.getRawValue();
    this.api.changePaymentMethod(Number(value.contractId), Number(value.paymentMethodId)).subscribe({
      next: () => {
        this.notices.success('Forma de pago actualizada');
        this.changePaymentForm.reset();
        this.loadContracts();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cambiar la forma de pago'),
    });
  }

  cancel(contract: ContractItem): void {
    this.api.cancelContract(contract.id).subscribe({
      next: () => {
        this.notices.success(`Contrato #${contract.id} cancelado`);
        this.loadContracts();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo cancelar'),
    });
  }

  private advance(turn: TurnItem, status: string, done: () => void): void {
    if (!turn.attentionId) {
      return;
    }
    this.api.advanceAttention(turn.attentionId, status).subscribe({
      next: () => {
        done();
        this.loadTurns();
        this.loadClientTurns();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo actualizar el turno'),
    });
  }

  private select(client: ClientItem): void {
    this.client = client;
    this.searchForm.patchValue({ identification: client.identification });
    this.view.markForCheck();
    this.loadContracts();
    this.loadClientTurns();
  }

  private loadClientTurns(): void {
    if (!this.client) {
      this.clientTurns = [];
      return;
    }
    this.api.clientTurns(this.client.id).subscribe({
      next: (turns) => this.assign(() => (this.clientTurns = turns)),
      error: () => this.assign(() => (this.clientTurns = this.turns.filter((turn) => turn.clientId === this.client?.id))),
    });
  }

  private suggestAmount(contractId: number | null): void {
    const contract = this.contracts.find((item) => item.id === contractId);
    const price = this.services.find((service) => service.id === contract?.serviceId)?.price;
    if (price !== undefined) {
      this.paymentForm.patchValue({ amount: price }, { emitEvent: false });
    }
  }

  private loadAssignments(): void {
    this.api.myCashes().subscribe({
      next: (assignments) =>
        this.assign(() => {
          this.assignments = assignments;
          const selected = assignments.find((assignment) => assignment.sessionActive) ?? assignments[0];
          if (selected && !this.sessionForm.getRawValue().cashId) {
            this.sessionForm.patchValue({ cashId: selected.cashId });
          }
        }),
      error: () => this.notices.error('No se pudieron cargar tus cajas'),
    });
  }

  private loadTurns(): void {
    this.api.turns().subscribe({
      next: (turns) => this.assign(() => (this.turns = turns)),
      error: () => this.notices.error('No se pudieron cargar los turnos'),
    });
  }

  private loadContracts(): void {
    if (!this.client) {
      return;
    }
    this.api.contracts(this.client.id).subscribe({
      next: (contracts) => this.assign(() => (this.contracts = contracts)),
    });
  }

  private assign(update: () => void): void {
    update();
    this.view.markForCheck();
  }
}
