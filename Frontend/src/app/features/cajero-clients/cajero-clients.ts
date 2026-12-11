import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ClientItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-cajero-clients',
  standalone: false,
  templateUrl: './cajero-clients.html',
})
export class CajeroClients implements OnInit {
  clients: ClientItem[] = [];
  found?: ClientItem;
  readonly searchForm;
  readonly form;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
  ) {
    this.searchForm = formBuilder.nonNullable.group({
      identification: ['', [Validators.required, Validators.pattern(/^\d{10,13}$/)]],
    });
    this.form = formBuilder.nonNullable.group({
      name: ['', Validators.required],
      lastName: ['', Validators.required],
      identification: ['', [Validators.required, Validators.pattern(/^\d{10,13}$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^09\d{8,}$/)]],
      address: ['', [Validators.required, Validators.minLength(20), Validators.maxLength(100)]],
      referenceAddress: ['', [Validators.required, Validators.minLength(20), Validators.maxLength(100)]],
    });
  }

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.clients().subscribe({
      next: (clients) => (this.clients = clients),
      error: () => this.notices.error('No se pudieron cargar los clientes'),
    });
  }

  search(): void {
    if (this.searchForm.invalid) {
      this.searchForm.markAllAsTouched();
      return;
    }
    this.api.findClient(this.searchForm.getRawValue().identification).subscribe({
      next: (client) => (this.found = client),
      error: () => this.notices.error('Cliente no encontrado'),
    });
  }

  create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.api.createClient(this.form.getRawValue()).subscribe({
      next: () => {
        this.notices.success('Cliente registrado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo registrar el cliente'),
    });
  }
}
