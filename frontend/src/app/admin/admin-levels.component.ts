import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ContentApiService, describeApiError } from '../core/content-api.service';
import { AdminApiService } from './admin-api.service';
import { AdminLevel } from './admin.models';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-admin-levels',
  styleUrl: './admin.scss',
  templateUrl: './admin-levels.component.html',
})
export class AdminLevelsComponent {
  private readonly api = inject(AdminApiService);
  private readonly contentApi = inject(ContentApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected levels: AdminLevel[] = [];
  protected loading = true;
  protected saving = false;
  protected editingId: number | null = null;
  protected errorMessage = '';
  protected successMessage = '';
  protected readonly form = new FormGroup({
    code: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(3)] }),
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(50)] }),
    description: new FormControl('', { nonNullable: true, validators: [Validators.maxLength(255)] }),
  });

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getLevels().subscribe({
      next: (levels) => {
        this.levels = levels;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected edit(level: AdminLevel): void {
    this.editingId = level.id;
    this.errorMessage = '';
    this.successMessage = '';
    this.form.reset({
      code: level.code,
      name: level.name,
      description: level.description ?? '',
    });
  }

  protected cancelEdit(): void {
    this.editingId = null;
    this.form.reset({ code: '', name: '', description: '' });
  }

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving) {
      return;
    }
    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';
    const request = this.form.getRawValue();
    const action = this.editingId === null
      ? this.api.createLevel(request)
      : this.api.updateLevel(this.editingId, request);
    action.subscribe({
      next: () => {
        this.contentApi.invalidateLevels();
        this.successMessage = this.editingId === null ? 'Đã thêm cấp độ.' : 'Đã cập nhật cấp độ.';
        this.saving = false;
        this.cancelEdit();
        this.load();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.saving = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected remove(level: AdminLevel): void {
    if (!window.confirm(`Xóa cấp độ ${level.code}?`)) {
      return;
    }
    this.errorMessage = '';
    this.successMessage = '';
    this.api.deleteLevel(level.id).subscribe({
      next: () => {
        this.contentApi.invalidateLevels();
        this.successMessage = `Đã xóa cấp độ ${level.code}.`;
        this.load();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }
}
