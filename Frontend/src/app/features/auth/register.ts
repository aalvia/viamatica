import { Component, signal } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { fieldError } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-register',
  standalone: false,
  templateUrl: './register.html',
})
export class Register {
  readonly form: FormGroup;
  readonly saving = signal(false);
  readonly created = signal<{ username: string; turn: string } | null>(null);

  constructor(
    formBuilder: FormBuilder,
    private readonly auth: AuthService,
    private readonly notices: NotificationService,
  ) {
    this.form = formBuilder.nonNullable.group({
      username: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z0-9]{8,20}$/)]],
      password: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Z])(?=.*\d).{8,30}$/)]],
      name: ['', Validators.required],
      lastName: ['', Validators.required],
      identification: ['', [Validators.required, Validators.pattern(/^\d{10,13}$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^09\d{8,}$/)]],
      address: ['', [Validators.required, Validators.minLength(20), Validators.maxLength(100)]],
      referenceAddress: ['', [Validators.required, Validators.minLength(20), Validators.maxLength(100)]],
    });
  }

  error(name: string): string | null {
    return fieldError(this.form, name);
  }

  submit(): void {
    if (this.saving() || this.created()) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error(this.pendingErrors());
      return;
    }
    const value = this.form.getRawValue();
    this.saving.set(true);
    this.auth.register(value).subscribe({
      next: () => this.requestTurn(value.username, value.password),
      error: (error) => {
        this.saving.set(false);
        this.notices.error(error?.error?.message ?? 'No se pudo registrar');
      },
    });
  }

  private requestTurn(username: string, password: string): void {
    this.auth.requestContractTurn(username, password).subscribe({
      next: (result) => {
        this.saving.set(false);
        this.created.set({ username, turn: result.turn.description });
      },
      error: (error) => {
        this.saving.set(false);
        this.notices.error(error?.error?.message ?? 'La cuenta se creó, pero no se pudo solicitar el turno');
      },
    });
  }

  private pendingErrors(): string {
    const messages = ['username', 'password', 'name', 'lastName', 'identification', 'email', 'phoneNumber', 'address', 'referenceAddress']
      .map((name) => this.error(name))
      .filter((message): message is string => !!message);
    return messages.join(' ');
  }
}
