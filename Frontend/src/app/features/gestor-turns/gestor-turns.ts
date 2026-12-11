import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CashItem, TurnItem, UserItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-gestor-turns',
  standalone: false,
  templateUrl: './gestor-turns.html',
})
export class GestorTurns implements OnInit {
  cashes: CashItem[] = [];
  cashiers: UserItem[] = [];
  turns: TurnItem[] = [];
  readonly assignCashier: FormGroup;
  readonly generate: FormGroup;
  readonly assignTurn: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
    private readonly view: ChangeDetectorRef,
  ) {
    this.assignCashier = formBuilder.nonNullable.group({
      cashId: [null, Validators.required],
      userId: [null, Validators.required],
    });
    this.generate = formBuilder.nonNullable.group({
      attentionTypeId: [1, [Validators.required, Validators.min(1)]],
    });
    this.assignTurn = formBuilder.nonNullable.group({
      turnId: [null, Validators.required],
      cashId: [null, Validators.required],
    });
  }

  ngOnInit(): void {
    this.api.cashes().subscribe({
      next: (cashes) => {
        this.cashes = cashes;
        this.view.markForCheck();
      },
      error: () => this.notices.error('No se pudieron cargar las cajas'),
    });
    this.api.users().subscribe({
      next: (users) => {
        this.cashiers = users.filter((user) => user.role === 'CAJERO' && user.status === 'ACT');
        this.view.markForCheck();
      },
      error: () => this.notices.error('No se pudieron cargar los cajeros'),
    });
    this.reloadTurns();
  }

  reloadTurns(): void {
    this.api.turns().subscribe({
      next: (turns) => {
        this.turns = turns;
        this.view.markForCheck();
      },
    });
  }

  cashName(cashId: number | null): string {
    if (cashId == null) {
      return 'Sin caja';
    }
    return this.cashes.find((cash) => cash.id === cashId)?.description ?? `Caja ${cashId}`;
  }

  assignFromList(turn: TurnItem): void {
    this.assignTurn.patchValue({ turnId: turn.id });
    this.notices.success(`Turno ${turn.description} listo para asignar. Elige la caja y pulsa Asignar turno`);
  }

  saveCashier(): void {
    if (this.assignCashier.invalid) {
      this.assignCashier.markAllAsTouched();
      this.notices.error('Elige caja y cajero. Cada caja admite máximo 2');
      return;
    }
    const value = this.assignCashier.getRawValue();
    this.api.assignCashier(Number(value.cashId), Number(value.userId)).subscribe({
      next: () => this.notices.success('Cajero asignado'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo asignar el cajero'),
    });
  }

  saveTurn(): void {
    if (this.generate.invalid) {
      this.generate.markAllAsTouched();
      return;
    }
    this.api.generateTurn(Number(this.generate.getRawValue().attentionTypeId)).subscribe({
      next: () => {
        this.notices.success('Turno generado');
        this.reloadTurns();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo generar el turno'),
    });
  }

  linkTurn(): void {
    if (this.assignTurn.invalid) {
      this.assignTurn.markAllAsTouched();
      this.notices.error('Elige el turno y la caja');
      return;
    }
    const value = this.assignTurn.getRawValue();
    this.api.assignTurn(Number(value.turnId), Number(value.cashId)).subscribe({
      next: () => {
        this.notices.success('Turno asignado a la caja');
        this.reloadTurns();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo asignar el turno'),
    });
  }
}
