import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { describeApiError } from '../core/content-api.service';
import { AdminApiService } from './admin-api.service';
import { AdminUser, AdminUserPage } from './admin.models';

@Component({
  selector: 'app-admin-users',
  styleUrl: './admin.scss',
  templateUrl: './admin-users.component.html',
})
export class AdminUsersComponent {
  private readonly api = inject(AdminApiService);
  private readonly auth = inject(AuthService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected result: AdminUserPage | null = null;
  protected page = 0;
  protected readonly pageSize = 20;
  protected keyword = '';
  protected searchText = '';
  protected loading = true;
  protected pendingId: number | null = null;
  protected errorMessage = '';
  protected successMessage = '';

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getUsers(this.page, this.pageSize, this.keyword).subscribe({
      next: (result) => {
        this.result = result;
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

  protected search(): void {
    this.page = 0;
    this.keyword = this.searchText.trim();
    this.load();
  }

  protected changePage(offset: number): void {
    const next = this.page + offset;
    if (next < 0 || next >= (this.result?.totalPages ?? 0)) {
      return;
    }
    this.page = next;
    this.load();
  }

  protected roleOf(user: AdminUser): 'ROLE_USER' | 'ROLE_ADMIN' {
    return user.roles.includes('ROLE_ADMIN') ? 'ROLE_ADMIN' : 'ROLE_USER';
  }

  protected isCurrentUser(user: AdminUser): boolean {
    return this.auth.currentUser()?.id === user.id;
  }

  protected updateRole(user: AdminUser, event: Event): void {
    const role = (event.target as HTMLSelectElement).value;
    if (role !== 'ROLE_USER' && role !== 'ROLE_ADMIN') {
      return;
    }
    this.update(user, role, user.enabled);
  }

  protected toggleEnabled(user: AdminUser): void {
    this.update(user, this.roleOf(user), !user.enabled);
  }

  private update(user: AdminUser, role: 'ROLE_USER' | 'ROLE_ADMIN', enabled: boolean): void {
    this.pendingId = user.id;
    this.errorMessage = '';
    this.successMessage = '';
    this.api.updateUser(user.id, { role, enabled }).subscribe({
      next: (updated) => {
        if (this.result) {
          this.result = {
            ...this.result,
            items: this.result.items.map((item) => item.id === updated.id ? updated : item),
          };
        }
        this.pendingId = null;
        this.successMessage = 'Đã cập nhật tài khoản.';
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.pendingId = null;
        this.errorMessage = describeApiError(error);
        this.load();
        this.changeDetector.markForCheck();
      },
    });
  }
}
