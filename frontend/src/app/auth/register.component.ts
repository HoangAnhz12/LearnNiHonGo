import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormControl, FormGroup, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { describeApiError } from '../core/content-api.service';
import { SiteSettingsService } from '../core/site-settings.service';
import { AuthService } from './auth.service';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-register',
  styleUrl: './auth.scss',
  templateUrl: './register.component.html',
})
export class RegisterComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly changeDetector = inject(ChangeDetectorRef);
  protected readonly siteSettings = inject(SiteSettingsService);

  protected readonly form = new FormGroup({
    fullName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100)],
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email, Validators.maxLength(255)],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8), Validators.maxLength(72)],
    }),
    confirmPassword: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });
  protected submitting = false;
  protected errorMessage = '';
  protected settingsError = '';

  constructor() {
    this.siteSettings.loadPublic().subscribe({
      error: (error: unknown) => {
        this.settingsError = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected submit(): void {
    if (this.form.invalid || this.submitting) {
      this.form.markAllAsTouched();
      return;
    }

    const { fullName, email, password, confirmPassword } = this.form.getRawValue();
    if (password !== confirmPassword) {
      this.errorMessage = 'Mật khẩu xác nhận không khớp.';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.auth.register(fullName, email, password)
      .pipe(finalize(() => {
        this.submitting = false;
        this.changeDetector.markForCheck();
      }))
      .subscribe({
        next: () => void this.router.navigateByUrl('/dashboard'),
        error: (error: unknown) => {
          this.errorMessage = describeApiError(error);
          this.changeDetector.markForCheck();
        },
      });
  }
}
