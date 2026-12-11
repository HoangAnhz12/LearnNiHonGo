import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ContentApiService, describeApiError } from '../core/content-api.service';
import { ContentKind, JlptLevel } from '../core/content.models';

interface LearningCard {
  kind: ContentKind;
  title: string;
  subtitle: string;
  icon: string;
  route: string;
}

@Component({
  imports: [RouterLink],
  selector: 'app-dashboard',
  styleUrl: './dashboard.component.scss',
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent {
  private readonly api = inject(ContentApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected levels: JlptLevel[] = [];
  protected counts: Record<ContentKind, number> = {
    vocabulary: 0,
    kanji: 0,
    grammar: 0,
  };
  protected loading = true;
  protected errorMessage = '';

  protected readonly learningCards: LearningCard[] = [
    { kind: 'vocabulary', title: 'Từ vựng', subtitle: 'Từ mới và cách đọc', icon: 'あ', route: '/vocabulary' },
    { kind: 'kanji', title: 'Kanji', subtitle: 'Hán tự và nét viết', icon: '漢', route: '/kanji' },
    { kind: 'grammar', title: 'Ngữ pháp', subtitle: 'Mẫu câu và cách dùng', icon: '文', route: '/grammar' },
  ];

  constructor() {
    this.loadDashboard();
  }

  protected loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getDashboard().subscribe({
      next: (result) => {
        this.levels = result.levels;
        this.counts = {
          vocabulary: result.vocabularyCount,
          kanji: result.kanjiCount,
          grammar: result.grammarCount,
        };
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

  protected countFor(kind: ContentKind): number {
    return this.counts[kind];
  }
}
