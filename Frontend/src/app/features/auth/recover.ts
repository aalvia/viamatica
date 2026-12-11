import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-recover',
  standalone: false,
  templateUrl: './recover.html',
})
export class Recover {
  readonly requestForm;
  readonly resetForm;
  resetToken = '';

  constructor(
    formBuilder: FormBuilder,
    private readonly auth: AuthService,
    private readonly notices: NotificationService,
  ) {
    this.requestForm = formBuilder.nonNullable.group({
      username: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z0-9]{8,20}$/)]],
    });
    this.resetForm = formBuilder.nonNullable.group({
      password: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Z])(?=.*\d).{8,30}$/)]],
    });
  }

  request(): void {
    if (this.requestForm.invalid) {
      this.requestForm.markAllAsTouched();
      return;
    }
    this.auth.recover(this.requestForm.getRawValue().username).subscribe({
      next: (token) => {
        this.resetToken = token;
        this.notices.success('Se generó el token de recuperación');
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo recuperar la contraseña'),
    });
  }

  reset(): void {
    if (this.resetForm.invalid || !this.resetToken) {
      this.resetForm.markAllAsTouched();
      return;
    }
    this.auth.reset(this.resetToken, this.resetForm.getRawValue().password).subscribe({
      next: () => this.notices.success('Contraseña actualizada'),
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo actualizar la contraseña'),
    });
  }
}
