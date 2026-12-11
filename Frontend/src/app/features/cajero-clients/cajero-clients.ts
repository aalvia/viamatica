import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BulkResult, ClientItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { addressValidators, fieldError, identificationValidators, phoneValidators } from '../../core/form-rules';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-cajero-clients',
  standalone: false,
  templateUrl: './cajero-clients.html',
})
export class CajeroClients implements OnInit {
  clients: ClientItem[] = [];
  found?: ClientItem;
  editing = false;
  importResult?: BulkResult;
  readonly searchForm: FormGroup;
  readonly form: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
    private readonly view: ChangeDetectorRef,
  ) {
    this.searchForm = formBuilder.nonNullable.group({ identification: ['', identificationValidators] });
    this.form = formBuilder.nonNullable.group({
      name: ['', Validators.required],
      lastName: ['', Validators.required],
      identification: ['', identificationValidators],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', phoneValidators],
      address: ['', addressValidators],
      referenceAddress: ['', addressValidators],
    });
  }

  ngOnInit(): void {
    this.reload();
  }

  error(target: FormGroup, name: string): string | null {
    return fieldError(target, name);
  }

  reload(): void {
    this.api.clients().subscribe({
      next: (clients) => {
        this.clients = clients;
        this.view.markForCheck();
      },
      error: () => this.notices.error('No se pudieron cargar los clientes'),
    });
  }

  search(): void {
    if (this.searchForm.invalid) {
      this.searchForm.markAllAsTouched();
      this.notices.error('La identificación no cumple el formato');
      return;
    }
    this.api.findClient(this.searchForm.getRawValue().identification).subscribe({
      next: (client) => {
        this.edit(client);
        this.notices.success('Cliente encontrado. Ya puedes actualizarlo');
      },
      error: () => this.notices.error('Cliente no encontrado'),
    });
  }

  edit(client: ClientItem): void {
    this.found = client;
    this.editing = true;
    this.form.patchValue(client);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error('Revisa los datos del cliente antes de guardar');
      return;
    }
    const value = this.form.getRawValue();
    const request = this.editing && this.found
      ? this.api.updateClient(this.found.id, value)
      : this.api.createClient(value);
    request.subscribe({
      next: () => {
        this.notices.success(this.editing ? 'Cliente actualizado' : 'Cliente registrado');
        this.editing = false;
        this.form.reset();
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo guardar el cliente'),
    });
  }

  deactivate(id: number): void {
    this.api.deactivateClient(id).subscribe({
      next: () => {
        this.notices.success('Cliente desactivado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo desactivar'),
    });
  }

  activate(id: number): void {
    this.api.activateClient(id).subscribe({
      next: () => {
        this.notices.success('Cliente activado');
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo activar'),
    });
  }

  import(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file || !/\.(xlsx|csv)$/i.test(file.name)) {
      this.notices.error('Selecciona un archivo .xlsx o .csv');
      return;
    }
    this.api.importClients(file).subscribe({
      next: (result) => {
        this.importResult = result;
        this.view.markForCheck();
        this.notices.success(`Se importaron ${result.created} clientes`);
        this.reload();
      },
      error: (error) => this.notices.error(error?.error?.message ?? 'No se pudo importar el archivo'),
    });
  }
}
