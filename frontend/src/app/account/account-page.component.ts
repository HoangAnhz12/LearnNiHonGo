import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin, finalize } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { describeApiError, ContentApiService } from '../core/content-api.service';
import { ContentKind, JlptLevel } from '../core/content.models';
import { AccountService } from './account.service';
import { AccountProfile, ProgressCategory, ProgressSummary } from './account.models';

interface ProgressCard {
  kind: ContentKind;
  title: string;
  subtitle: string;
  route: string;
  category: ProgressCategory;
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-account-page',
  styleUrl: './account-page.component.scss',
  templateUrl: './account-page.component.html',
})
export class AccountPageComponent {
  private readonly accountApi = inject(AccountService);
  private readonly contentApi = inject(ContentApiService);
  private readonly auth = inject(AuthService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected profile: AccountProfile | null = null;
  protected levels: JlptLevel[] = [];
  protected progress: ProgressSummary | null = null;
  protected loading = true;
  protected saving = false;
  protected errorMessage = '';
  protected successMessage = '';

  protected readonly form = new FormGroup({
    fullName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100)],
    }),
    learningLevelId: new FormControl<number | null>(null),
  });

  constructor() {
    this.loadAccount();
  }

  protected get progressCards(): ProgressCard[] {
    if (!this.progress) {
      return [];
    }
    return [
      {
        kind: 'vocabulary',
        title: 'Từ vựng',
        subtitle: 'Từ đã đánh dấu học',
        route: '/vocabulary',
        category: this.progress.vocabulary,
      },
      {
        kind: 'kanji',
        title: 'Kanji',
        subtitle: 'Hán tự đã đánh dấu học',
        route: '/kanji',
        category: this.progress.kanji,
      },
      {
        kind: 'grammar',
        title: 'Ngữ pháp',
        subtitle: 'Mẫu câu đã đánh dấu học',
        route: '/grammar',
        category: this.progress.grammar,
      },
    ];
  }

  protected loadAccount(): void {
    this.loading = true;
    this.errorMessage = '';
    forkJoin({
      profile: this.accountApi.getProfile(),
      progress: this.accountApi.getProgress(),
      levels: this.contentApi.getLevels(),
    }).subscribe({
      next: ({ profile, progress, levels }) => {
        this.profile = profile;
        this.progress = progress;
        this.levels = levels;
        this.form.reset({
          fullName: profile.fullName,
          learningLevelId: profile.learningLevel?.id ?? null,
        });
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

  protected saveProfile(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || !this.profile || this.saving) {
      return;
    }

    const levelId = this.form.controls.learningLevelId.value;
    const learningLevel = this.levels.find((level) => level.id === levelId) ?? null;
    this.saving = true;
    this.successMessage = '';
    this.errorMessage = '';
    this.accountApi.updateProfile({
      fullName: this.form.controls.fullName.value.trim(),
      learningLevel,
    }).pipe(finalize(() => {
      this.saving = false;
      this.changeDetector.markForCheck();
    })).subscribe({
      next: (profile) => {
        this.profile = profile;
        this.auth.updateCurrentUser({
          id: profile.id,
          email: profile.email,
          fullName: profile.fullName,
          roles: this.auth.currentUser()?.roles ?? [],
        });
        this.successMessage = 'Đã lưu thông tin tài khoản.';
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected progressPercent(category: ProgressCategory): number {
    return category.total === 0 ? 0 : Math.round((category.learned / category.total) * 100);
  }
}
