import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminApiService } from './admin-api.service';
import { AdminSummary } from './admin.models';
import { describeApiError } from '../core/content-api.service';

@Component({
  imports: [RouterLink],
  selector: 'app-admin-dashboard',
  styleUrl: './admin.scss',
  templateUrl: './admin-dashboard.component.html',
})
export class AdminDashboardComponent {
  private readonly api = inject(AdminApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected summary: AdminSummary | null = null;
  protected loading = true;
  protected errorMessage = '';

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getSummary().subscribe({
      next: (summary) => {
        this.summary = summary;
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
}
