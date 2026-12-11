import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { DashboardItem } from '../../core/models/api-response';
import { CajaApiService } from '../../core/caja-api.service';
import { NotificationService } from '../../shared/notification.service';

@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  data?: DashboardItem;
  readonly form: FormGroup;

  constructor(
    formBuilder: FormBuilder,
    private readonly api: CajaApiService,
    private readonly notices: NotificationService,
    private readonly view: ChangeDetectorRef,
  ) {
    this.form = formBuilder.nonNullable.group({
      from: ['', Validators.required],
      to: ['', Validators.required],
    });
  }

  ngOnInit(): void {
    this.load();
  }

  filter(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notices.error('Indica el rango de fechas antes de filtrar');
      return;
    }
    const value = this.form.getRawValue();
    this.load(new Date(value.from).toISOString(), new Date(value.to).toISOString());
  }

  private load(from?: string, to?: string): void {
    this.api.dashboard(from, to).subscribe({
      next: (data) => {
        this.data = data;
        this.view.markForCheck();
      },
      error: () => this.notices.error('No se pudieron cargar los indicadores'),
    });
  }
}
