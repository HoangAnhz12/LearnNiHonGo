import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { describeApiError } from '../core/content-api.service';
import { AdminApiService } from './admin-api.service';
import { SiteSettings } from './admin.models';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-admin-settings',
  styleUrl: './admin.scss',
  templateUrl: './admin-settings.component.html',
})
export class AdminSettingsComponent {
  private readonly api = inject(AdminApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected loading = true;
  protected settingsLoaded = false;
  protected saving = false;
  protected errorMessage = '';
  protected successMessage = '';
  protected readonly form = new FormGroup({
    siteName: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(80)] }),
    tagline: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
    announcement: new FormControl('', { nonNullable: true, validators: [Validators.maxLength(500)] }),
    registrationOpen: new FormControl(true, { nonNullable: true }),
    contactEmail: new FormControl('', { nonNullable: true, validators: [Validators.email, Validators.maxLength(255)] }),
    contactUrl: new FormControl('', {
      nonNullable: true,
      validators: [Validators.maxLength(500), Validators.pattern('^https?://\\S+$')],
    }),
  });

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.loadSettings().subscribe({
      next: (settings) => {
        this.form.reset({
          siteName: settings.siteName,
          tagline: settings.tagline,
          announcement: settings.announcement ?? '',
          registrationOpen: settings.registrationOpen,
          contactEmail: settings.contactEmail ?? '',
          contactUrl: settings.contactUrl ?? '',
        });
        this.settingsLoaded = true;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.settingsLoaded = false;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving) {
      return;
    }
    const values = this.form.getRawValue();
    const settings: SiteSettings = {
      ...values,
      announcement: values.announcement.trim() || null,
      contactEmail: values.contactEmail.trim() || null,
      contactUrl: values.contactUrl.trim() || null,
    };
    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';
    this.api.saveSettings(settings).subscribe({
      next: () => {
        this.saving = false;
        this.successMessage = 'Đã lưu cài đặt website.';
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.saving = false;
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }
}
