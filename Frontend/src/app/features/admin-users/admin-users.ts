import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { UserItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-admin-users',
  standalone: false,
  templateUrl: './admin-users.html',
})
export class AdminUsers implements OnInit {
  users: UserItem[] = [];
  readonly form;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {
    this.form = formBuilder.nonNullable.group({
      username: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z0-9]{8,20}$/)]],
      password: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Z])(?=.*\d).{8,30}$/)]],
      email: ['', [Validators.required, Validators.email]],
      role: ['CAJERO', Validators.required],
    });
  }

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.users().subscribe({
      next: (users) => (this.users = users),
      error: () => this.notices.error('No se pudieron cargar los usuarios'),
    });
  }

  create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.api.createUser(this.form.getRawValue()).subscribe({
      next: () => {
        this.notices.success('Usuario creado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo crear el usuario'),
    });
  }

  approve(id: number): void {
    this.api.approveUser(id).subscribe({
      next: () => {
        this.notices.success('Usuario aprobado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo aprobar'),
    });
  }
}
