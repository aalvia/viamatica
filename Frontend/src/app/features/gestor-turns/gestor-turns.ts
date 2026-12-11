import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { CashItem, TurnItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-gestor-turns',
  standalone: false,
  templateUrl: './gestor-turns.html',
})
export class GestorTurns implements OnInit {
  cashes: CashItem[] = [];
  turns: TurnItem[] = [];
  readonly assignCashier;
  readonly generate;
  readonly assignTurn;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {
    this.assignCashier = formBuilder.nonNullable.group({
      cashId: [0, Validators.required],
      userId: [0, Validators.required],
    });
    this.generate = formBuilder.nonNullable.group({
      attentionTypeId: [1, Validators.required],
    });
    this.assignTurn = formBuilder.nonNullable.group({
      turnId: [0, Validators.required],
      cashId: [0, Validators.required],
    });
  }

  ngOnInit(): void {
    this.api.cashes().subscribe({ next: (cashes) => (this.cashes = cashes) });
    this.reloadTurns();
  }

  reloadTurns(): void {
    this.api.turns().subscribe({ next: (turns) => (this.turns = turns) });
  }

  saveCashier(): void {
    const value = this.assignCashier.getRawValue();
    this.api.assignCashier(Number(value.cashId), Number(value.userId)).subscribe({
      next: () => this.notices.success('Cajero asignado'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo asignar el cajero'),
    });
  }

  saveTurn(): void {
    this.api.generateTurn(Number(this.generate.getRawValue().attentionTypeId)).subscribe({
      next: () => {
        this.notices.success('Turno generado');
        this.reloadTurns();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo generar el turno'),
    });
  }

  linkTurn(): void {
    const value = this.assignTurn.getRawValue();
    this.api.assignTurn(Number(value.turnId), Number(value.cashId)).subscribe({
      next: () => this.notices.success('Turno asignado a la caja'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo asignar el turno'),
    });
  }
}
