import { Component } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { fieldError, passwordValidators, usernameValidators } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-login',
  standalone: false,
  templateUrl: './login.html',
})
export class Login {
  readonly form: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly auth: AuthService,
    private readonly router: Router,
    private readonly notices: NotificationService,
  ) {
    this.form = formBuilder.nonNullable.group({
      username: ['', usernameValidators],
      password: ['', passwordValidators],
    });
  }

  error(name: string): string | null {
    return fieldError(this.form, name);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error('Revisa los datos antes de continuar');
      return;
    }
    const value = this.form.getRawValue();
    this.auth.login(value.username, value.password).subscribe({
      next: () => {
        this.notices.success('Sesión iniciada');
        void this.router.navigate(['/home']);
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo iniciar sesión'),
    });
  }
}
