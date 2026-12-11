import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { BulkResult, UserItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { fieldError, optionalPassword, passwordValidators, usernameValidators } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';
import { Validators } from '@angular/forms';

@Component({
  selector: 'app-admin-users',
  standalone: false,
  templateUrl: './admin-users.html',
})
export class AdminUsers implements OnInit {
  users: UserItem[] = [];
  selected?: UserItem;
  importResult?: BulkResult;
  readonly form: FormGroup;
  readonly editForm: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
    private readonly view: ChangeDetectorRef,
  ) {
    this.form = formBuilder.nonNullable.group({
      username: ['', usernameValidators],
      password: ['', passwordValidators],
      email: ['', [Validators.required, Validators.email]],
      role: ['CAJERO', Validators.required],
    });
    this.editForm = formBuilder.nonNullable.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', optionalPassword()],
      status: ['ACT', Validators.required],
    });
  }

  ngOnInit(): void {
    this.reload();
  }

  error(form: FormGroup, name: string): string | null {
    return fieldError(form, name);
  }

  reload(): void {
    this.api.users().subscribe({
      next: (users) => {
        this.users = users.filter((user) => user.role === 'GESTOR' || user.role === 'CAJERO');
        this.view.markForCheck();
      },
      error: () => this.notices.error('No se pudieron cargar los usuarios'),
    });
  }

  create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error('Revisa los datos antes de crear el usuario');
      return;
    }
    this.api.createUser(this.form.getRawValue()).subscribe({
      next: () => {
        this.notices.success('Usuario creado');
        this.form.reset({ username: '', password: '', email: '', role: 'CAJERO' });
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo crear el usuario'),
    });
  }

  select(user: UserItem): void {
    this.selected = user;
    this.editForm.patchValue({ email: user.email, password: '', status: user.status });
  }

  save(): void {
    if (!this.selected || this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }
    const value = this.editForm.getRawValue();
    this.api
      .updateUser(this.selected.id, {
        email: value.email,
        password: value.password || null,
        status: value.status,
      })
      .subscribe({
        next: () => {
          this.notices.success('Usuario actualizado');
          this.reload();
        },
        error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo actualizar'),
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

  deactivate(id: number): void {
    this.api.deactivateUser(id).subscribe({
      next: () => {
        this.notices.success('Usuario desactivado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo desactivar'),
    });
  }

  import(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file || !this.allowed(file.name)) {
      this.notices.error('Selecciona un archivo .xlsx o .csv');
      return;
    }
    this.api.importUsers(file).subscribe({
      next: (result) => {
        this.importResult = result;
        this.view.markForCheck();
        this.notices.success(`Se importaron ${result.created} usuarios`);
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo importar el archivo'),
    });
  }

  private allowed(name: string): boolean {
    const lower = name.toLowerCase();
    return lower.endsWith('.xlsx') || lower.endsWith('.csv');
  }
}
