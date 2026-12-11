import { Component } from '@angular/core';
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
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error(this.pendingErrors());
      return;
    }
    const value = this.form.getRawValue();
    this.auth.register(value).subscribe({
      next: () => this.notices.success('Registro creado. Ahora pulsa Solicitar turno de contratación para finalizarlo.'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo registrar'),
    });
  }

  requestTurn(): void {
    this.form.get('username')?.markAsTouched();
    this.form.get('password')?.markAsTouched();
    const username = this.error('username');
    const password = this.error('password');
    if (username || password) {
      this.notices.error([username, password].filter((message) => !!message).join(' '));
      return;
    }
    const value = this.form.getRawValue();
    this.auth.requestContractTurn(value.username, value.password).subscribe({
      next: () => this.notices.success('Turno de contratación solicitado. Ya puedes ingresar.'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo solicitar el turno. Regístrate primero.'),
    });
  }

  private pendingErrors(): string {
    const messages = ['username', 'password', 'name', 'lastName', 'identification', 'email', 'phoneNumber', 'address', 'referenceAddress']
      .map((name) => this.error(name))
      .filter((message): message is string => !!message);
    return messages.join(' ');
  }
}
