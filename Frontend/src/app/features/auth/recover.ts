import { Component, signal } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { fieldError, passwordValidators, usernameValidators } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-recover',
  standalone: false,
  templateUrl: './recover.html',
})
export class Recover {
  readonly requestForm: FormGroup;
  readonly resetForm: FormGroup;
  readonly resetToken = signal('');

  constructor(
    formBuilder: FormBuilder,
    private readonly auth: AuthService,
    private readonly router: Router,
    private readonly notices: NotificationService,
  ) {
    this.requestForm = formBuilder.nonNullable.group({
      username: ['', usernameValidators],
    });
    this.resetForm = formBuilder.nonNullable.group({
      password: ['', passwordValidators],
    });
  }

  error(form: FormGroup, name: string): string | null {
    return fieldError(form, name);
  }

  request(): void {
    if (this.requestForm.invalid) {
      this.requestForm.markAllAsTouched();
      this.notices.error('Revisa el usuario antes de continuar');
      return;
    }
    this.auth.recover(this.requestForm.getRawValue().username).subscribe({
      next: (token) => {
        this.resetToken.set(token);
        this.notices.success('Token generado. Define la nueva contraseña');
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo recuperar la contraseña'),
    });
  }

  reset(): void {
    if (!this.resetToken()) {
      this.notices.error('Primero solicita el token de recuperación');
      return;
    }
    if (this.resetForm.invalid) {
      this.resetForm.markAllAsTouched();
      this.notices.error('La contraseña no cumple el formato');
      return;
    }
    this.auth.reset(this.resetToken(), this.resetForm.getRawValue().password).subscribe({
      next: () => {
        this.notices.success('Contraseña actualizada. Ya puedes ingresar');
        void this.router.navigate(['/auth/login']);
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo actualizar la contraseña'),
    });
  }
}
