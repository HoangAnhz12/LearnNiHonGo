import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { combineLatest } from 'rxjs';
import { ProgressService } from '../account/progress.service';
import { AuthService } from '../auth/auth.service';
import { ContentApiService, describeApiError } from '../core/content-api.service';
import {
  ContentItem,
  ContentKind,
  ContentPayload,
  GrammarPayload,
  JlptLevel,
  KanjiPayload,
  PageResult,
  VocabularyPayload,
} from '../core/content.models';

type FormFieldKey =
  | 'kanji'
  | 'hiragana'
  | 'katakana'
  | 'romaji'
  | 'meaningVi'
  | 'wordType'
  | 'character'
  | 'onReading'
  | 'kunReading'
  | 'strokeCount'
  | 'radical'
  | 'title'
  | 'structureText'
  | 'usageDetail'
  | 'similarPatterns'
  | 'distinctions';

interface FieldDefinition {
  key: FormFieldKey;
  label: string;
  type: 'text' | 'number' | 'textarea';
  placeholder: string;
  required?: boolean;
}

interface EditorForm {
  jlptLevelId: FormControl<number | null>;
  kanji: FormControl<string>;
  hiragana: FormControl<string>;
  katakana: FormControl<string>;
  romaji: FormControl<string>;
  meaningVi: FormControl<string>;
  wordType: FormControl<string>;
  character: FormControl<string>;
  onReading: FormControl<string>;
  kunReading: FormControl<string>;
  strokeCount: FormControl<number | null>;
  radical: FormControl<string>;
  title: FormControl<string>;
  structureText: FormControl<string>;
  usageDetail: FormControl<string>;
  similarPatterns: FormControl<string>;
  distinctions: FormControl<string>;
}

interface BulkPreviewRow {
  line: number;
  title: string;
  meaning: string;
}

const textFieldKeys: FormFieldKey[] = [
  'kanji', 'hiragana', 'katakana', 'romaji', 'meaningVi', 'wordType',
  'character', 'onReading', 'kunReading', 'radical', 'title', 'structureText',
  'usageDetail', 'similarPatterns', 'distinctions',
];

const fieldDefinitions: Record<ContentKind, FieldDefinition[]> = {
  vocabulary: [
    { key: 'kanji', label: 'Kanji', type: 'text', placeholder: '例: 学校' },
    { key: 'hiragana', label: 'Hiragana', type: 'text', placeholder: '例: がっこう', required: true },
    { key: 'katakana', label: 'Katakana', type: 'text', placeholder: 'Ví dụ: カタカナ' },
    { key: 'romaji', label: 'Romaji', type: 'text', placeholder: 'Ví dụ: gakkou' },
    { key: 'meaningVi', label: 'Nghĩa tiếng Việt', type: 'textarea', placeholder: 'Nhập nghĩa của từ', required: true },
    { key: 'wordType', label: 'Loại từ', type: 'text', placeholder: 'Ví dụ: Danh từ' },
  ],
  kanji: [
    { key: 'character', label: 'Kanji', type: 'text', placeholder: '例: 学', required: true },
    { key: 'hiragana', label: 'Cách đọc Hiragana', type: 'text', placeholder: 'Ví dụ: がく' },
    { key: 'onReading', label: 'On-yomi', type: 'text', placeholder: 'Ví dụ: ガク' },
    { key: 'kunReading', label: 'Kun-yomi', type: 'text', placeholder: 'Ví dụ: まなぶ' },
    { key: 'meaningVi', label: 'Nghĩa tiếng Việt', type: 'textarea', placeholder: 'Nhập nghĩa của kanji', required: true },
    { key: 'strokeCount', label: 'Số nét', type: 'number', placeholder: 'Ví dụ: 8' },
    { key: 'radical', label: 'Bộ thủ', type: 'text', placeholder: 'Ví dụ: 子' },
  ],
  grammar: [
    { key: 'title', label: 'Mẫu ngữ pháp', type: 'text', placeholder: 'Ví dụ: ～があります', required: true },
    { key: 'structureText', label: 'Cấu trúc', type: 'text', placeholder: 'Ví dụ: N + があります' },
    { key: 'meaningVi', label: 'Ý nghĩa tiếng Việt', type: 'textarea', placeholder: 'Nhập ý nghĩa', required: true },
    { key: 'usageDetail', label: 'Cách dùng', type: 'textarea', placeholder: 'Giải thích cách sử dụng' },
    { key: 'similarPatterns', label: 'Mẫu tương tự', type: 'textarea', placeholder: 'Các mẫu có ý nghĩa gần giống' },
    { key: 'distinctions', label: 'Phân biệt', type: 'textarea', placeholder: 'Điểm khác biệt cần lưu ý' },
  ],
};

function isContentKind(value: unknown): value is ContentKind {
  return value === 'vocabulary' || value === 'kanji' || value === 'grammar';
}

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-content-page',
  styleUrl: './content-page.component.scss',
  templateUrl: './content-page.component.html',
})
export class ContentPageComponent {
  private readonly api = inject(ContentApiService);
  private readonly progressApi = inject(ProgressService);
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private loadRequest = 0;

  protected kind: ContentKind = 'vocabulary';
  protected managementMode = false;
  protected levels: JlptLevel[] = [];
  protected items: ContentItem[] = [];
  protected learnedIds = new Set<number>();
  protected pendingProgressIds = new Set<number>();
  protected result: PageResult<ContentItem> | null = null;
  protected page = 0;
  protected readonly pageSize = 12;
  protected keyword = '';
  protected selectedLevel = '';
  protected loading = true;
  protected saving = false;
  protected editorOpen = false;
  protected bulkImportOpen = false;
  protected bulkInput = '';
  protected bulkLevelId: number | null = null;
  protected bulkPayloads: ContentPayload[] = [];
  protected bulkPreviewRows: BulkPreviewRow[] = [];
  protected bulkErrors: string[] = [];
  protected bulkSaving = false;
  protected editingId: number | null = null;
  protected errorMessage = '';
  protected levelsError = '';
  protected successMessage = '';
  protected editorError = '';

  protected readonly form = new FormGroup<EditorForm>({
    jlptLevelId: new FormControl<number | null>(null, Validators.required),
    kanji: new FormControl('', { nonNullable: true }),
    hiragana: new FormControl('', { nonNullable: true }),
    katakana: new FormControl('', { nonNullable: true }),
    romaji: new FormControl('', { nonNullable: true }),
    meaningVi: new FormControl('', { nonNullable: true }),
    wordType: new FormControl('', { nonNullable: true }),
    character: new FormControl('', { nonNullable: true }),
    onReading: new FormControl('', { nonNullable: true }),
    kunReading: new FormControl('', { nonNullable: true }),
    strokeCount: new FormControl<number | null>(null),
    radical: new FormControl('', { nonNullable: true }),
    title: new FormControl('', { nonNullable: true }),
    structureText: new FormControl('', { nonNullable: true }),
    usageDetail: new FormControl('', { nonNullable: true }),
    similarPatterns: new FormControl('', { nonNullable: true }),
    distinctions: new FormControl('', { nonNullable: true }),
  });

  constructor() {
    this.loadLevels();

    combineLatest([this.route.data, this.route.paramMap, this.route.queryParamMap]).subscribe(
      ([data, routeParams, queryParams]) => {
        const routeKind = data['kind'] ?? routeParams.get('kind');
        if (!isContentKind(routeKind)) {
          return;
        }
        const changedKind = this.kind !== routeKind;
        const changedMode = this.managementMode !== (data['managementMode'] === true);
        this.kind = routeKind;
        this.managementMode = data['managementMode'] === true;
        this.selectedLevel = queryParams.get('level') ?? '';
        if (changedKind || changedMode) {
          this.page = 0;
          this.keyword = '';
          this.successMessage = '';
          this.items = [];
          this.result = null;
        }
        this.updateValidators();
        this.loadItems();
      },
    );
  }

  protected loadLevels(): void {
    this.levelsError = '';
    this.api.getLevels().subscribe({
      next: (levels) => {
        this.levels = levels;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.levelsError = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected get title(): string {
    return this.kind === 'vocabulary'
      ? 'Từ vựng'
      : this.kind === 'kanji' ? 'Kanji' : 'Ngữ pháp';
  }

  protected get description(): string {
    return this.kind === 'vocabulary'
      ? 'Mở rộng vốn từ với cách đọc và nghĩa tiếng Việt.'
      : this.kind === 'kanji'
        ? 'Ghi nhớ Hán tự, cách đọc và bộ thủ theo từng cấp độ.'
        : 'Tra cứu cấu trúc câu, ý nghĩa và cách sử dụng.';
  }

  protected get fields(): FieldDefinition[] {
    return fieldDefinitions[this.kind];
  }

  protected get isAdmin(): boolean {
    return this.managementMode && (this.auth.currentUser()?.roles.includes('ROLE_ADMIN') ?? false);
  }

  protected get pageCount(): number {
    return this.result?.totalPages ?? 0;
  }

  protected get bulkColumns(): string[] {
    if (this.kind === 'vocabulary') {
      return ['Kanji', 'Hiragana (bắt buộc)', 'Katakana', 'Romaji', 'Nghĩa tiếng Việt (bắt buộc)', 'Loại từ'];
    }
    if (this.kind === 'kanji') {
      return ['Kanji (bắt buộc)', 'Hiragana', 'On-yomi', 'Kun-yomi', 'Nghĩa tiếng Việt (bắt buộc)', 'Số nét', 'Bộ thủ'];
    }
    return ['Mẫu ngữ pháp (bắt buộc)', 'Cấu trúc', 'Ý nghĩa (bắt buộc)', 'Cách dùng', 'Mẫu tương tự', 'Phân biệt'];
  }

  protected get bulkExample(): string {
    if (this.kind === 'vocabulary') {
      return '学校\tがっこう\t\tgakkou\ttrường học\tDanh từ';
    }
    if (this.kind === 'kanji') {
      return '学\tがく\tガク\tまなぶ\thọc\t8\t子';
    }
    return '～があります\tN + があります\tCó...\tDùng để diễn tả sự tồn tại\t\t';
  }

  protected get bulkReadyToSave(): boolean {
    return this.bulkPayloads.length > 0 && this.bulkErrors.length === 0 && !this.bulkSaving;
  }

  protected loadItems(): void {
    const requestId = ++this.loadRequest;
    const kind = this.kind;
    this.loading = true;
    this.errorMessage = '';
    this.api.getContent(kind, {
      page: this.page,
      size: this.pageSize,
      keyword: this.keyword.trim(),
      level: this.selectedLevel,
    }).subscribe({
      next: (result) => {
        if (requestId !== this.loadRequest) {
          return;
        }
        this.result = result;
        this.items = result.items;
        this.learnedIds = new Set(result.items.filter((item) => item.learned).map((item) => item.id));
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        if (requestId === this.loadRequest) {
          this.errorMessage = describeApiError(error);
          this.loading = false;
          this.changeDetector.markForCheck();
        }
      },
    });
  }

  protected isLearned(itemId: number): boolean {
    return this.learnedIds.has(itemId);
  }

  protected toggleLearned(item: ContentItem): void {
    if (this.pendingProgressIds.has(item.id)) {
      return;
    }
    const learned = !this.learnedIds.has(item.id);
    this.pendingProgressIds = new Set(this.pendingProgressIds).add(item.id);
    this.errorMessage = '';
    this.progressApi.setLearned(this.kind, item.id, learned).subscribe({
      next: () => {
        const updated = new Set(this.learnedIds);
        if (learned) {
          updated.add(item.id);
        } else {
          updated.delete(item.id);
        }
        this.learnedIds = updated;
        this.pendingProgressIds = this.withoutPending(item.id);
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.pendingProgressIds = this.withoutPending(item.id);
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  private withoutPending(itemId: number): Set<number> {
    const pending = new Set(this.pendingProgressIds);
    pending.delete(itemId);
    return pending;
  }

  protected search(): void {
    this.successMessage = '';
    this.page = 0;
    this.loadItems();
  }

  protected onSearchInput(event: Event): void {
    this.keyword = (event.target as HTMLInputElement).value;
  }

  protected onLevelChange(event: Event): void {
    this.successMessage = '';
    this.selectedLevel = (event.target as HTMLSelectElement).value;
    this.page = 0;
    this.loadItems();
  }

  protected changePage(offset: number): void {
    const nextPage = this.page + offset;
    if (nextPage < 0 || nextPage >= this.pageCount) {
      return;
    }
    this.successMessage = '';
    this.page = nextPage;
    this.loadItems();
  }

  protected openCreate(): void {
    if (this.levels.length === 0) {
      this.levelsError = 'Cần có ít nhất một cấp độ JLPT trước khi thêm nội dung.';
      return;
    }
    this.editingId = null;
    this.editorError = '';
    this.form.reset(this.emptyForm(this.levels[0].id));
    this.updateValidators();
    this.editorOpen = true;
  }

  protected openBulkImport(): void {
    if (!this.isAdmin) {
      return;
    }
    if (this.levels.length === 0) {
      this.levelsError = 'Cần có ít nhất một cấp độ JLPT trước khi nhập dữ liệu.';
      return;
    }
    const selected = this.levels.find((level) => level.code === this.selectedLevel) ?? this.levels[0];
    this.bulkLevelId = selected.id;
    this.bulkInput = '';
    this.bulkPayloads = [];
    this.bulkPreviewRows = [];
    this.bulkErrors = [];
    this.bulkImportOpen = true;
  }

  protected closeBulkImport(): void {
    if (!this.bulkSaving) {
      this.bulkImportOpen = false;
    }
  }

  protected onBulkInput(event: Event): void {
    this.bulkInput = (event.target as HTMLTextAreaElement).value;
    this.parseBulkInput();
  }

  protected onBulkLevelChange(event: Event): void {
    const value = Number((event.target as HTMLSelectElement).value);
    this.bulkLevelId = Number.isInteger(value) && value > 0 ? value : null;
    this.parseBulkInput();
  }

  protected saveBulkImport(): void {
    this.parseBulkInput();
    if (!this.bulkReadyToSave) {
      return;
    }
    const count = this.bulkPayloads.length;
    this.bulkSaving = true;
    this.errorMessage = '';
    this.api.createContentBatch(this.kind, this.bulkPayloads).subscribe({
      next: (created) => {
        this.bulkSaving = false;
        this.bulkImportOpen = false;
        this.successMessage = `Đã thêm ${created.length} mục ${this.title.toLowerCase()}.`;
        this.loadItems();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.bulkSaving = false;
        this.bulkErrors = [`Không thể lưu ${count} dòng. ${describeApiError(error)}`];
        this.changeDetector.markForCheck();
      },
    });
  }

  private parseBulkInput(): void {
    this.bulkPayloads = [];
    this.bulkPreviewRows = [];
    this.bulkErrors = [];
    const rows = this.bulkInput
      .replace(/\r/g, '')
      .split('\n')
      .map((text, index) => ({ line: index + 1, text }))
      .filter((row) => row.text.trim().length > 0);

    if (rows.length === 0) {
      return;
    }

    const firstCells = rows[0].text.split('\t').map((cell) => cell.trim());
    if (this.isBulkHeader(firstCells[0] ?? '')) {
      rows.shift();
    }
    if (rows.length > 500) {
      this.bulkErrors = ['Mỗi lần chỉ được nhập tối đa 500 dòng.'];
      return;
    }
    if (this.bulkLevelId === null && !this.hasPerRowLevels(rows)) {
      this.bulkErrors = ['Hãy chọn cấp độ JLPT hoặc thêm mã cấp độ (N5, N4...) ở đầu mỗi dòng.'];
      return;
    }

    const columnCount = this.bulkColumns.length;
    const requiredColumnCount = this.kind === 'vocabulary' ? 5 : this.kind === 'kanji' ? 5 : 3;
    const previewRows: BulkPreviewRow[] = [];

    for (const row of rows) {
      const cells = row.text.split('\t').map((cell) => cell.trim());
      let levelId = this.bulkLevelId;
      const rowLevel = this.levels.find((level) => level.code.toUpperCase() === (cells[0] ?? '').toUpperCase());
      if (rowLevel && cells.length >= requiredColumnCount + 1 && cells.length <= columnCount + 1) {
        levelId = rowLevel.id;
        cells.shift();
      }

      if (cells.length < requiredColumnCount || cells.length > columnCount) {
        this.bulkErrors.push(`Dòng ${row.line}: cần ${columnCount} cột theo thứ tự mẫu; cột tùy chọn để trống bằng tab.`);
        continue;
      }
      if (levelId === null) {
        this.bulkErrors.push(`Dòng ${row.line}: không xác định được cấp độ JLPT.`);
        continue;
      }
      while (cells.length < columnCount) {
        cells.push('');
      }

      const payload = this.createBulkPayload(cells, levelId, row.line);
      if (!payload) {
        continue;
      }
      this.bulkPayloads.push(payload);
      previewRows.push(this.bulkPreview(payload, row.line));
    }

    this.bulkPreviewRows = previewRows.slice(0, 5);
  }

  private hasPerRowLevels(rows: Array<{ line: number; text: string }>): boolean {
    return rows.every((row) => {
      const firstCell = row.text.split('\t', 1)[0].trim().toUpperCase();
      return this.levels.some((level) => level.code.toUpperCase() === firstCell);
    });
  }

  private isBulkHeader(firstCell: string): boolean {
    const normalized = firstCell.normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .replace(/[^a-z0-9]/g, '');
    const commonHeaders = ['jlpt', 'level', 'capdo', 'macapdo', 'majlpt'];
    if (commonHeaders.includes(normalized)) {
      return true;
    }
    if (this.kind === 'vocabulary') {
      return ['kanji', 'chuhan', 'hantu'].includes(normalized);
    }
    if (this.kind === 'kanji') {
      return ['kanji', 'character', 'hantu'].includes(normalized);
    }
    return ['title', 'maunguphap', 'mau'].includes(normalized);
  }

  private createBulkPayload(cells: string[], levelId: number, line: number): ContentPayload | null {
    const requiredIndices = this.kind === 'vocabulary' ? [1, 4] : this.kind === 'kanji' ? [0, 4] : [0, 2];
    const missing = requiredIndices.some((index) => !cells[index]);
    if (missing) {
      this.bulkErrors.push(`Dòng ${line}: thiếu trường bắt buộc.`);
      return null;
    }
    const optionalText = (value: string): string | null => value || null;

    if (this.kind === 'vocabulary') {
      const payload: VocabularyPayload = {
        jlptLevelId: levelId,
        kanji: optionalText(cells[0]),
        hiragana: cells[1],
        katakana: optionalText(cells[2]),
        romaji: optionalText(cells[3]),
        meaningVi: cells[4],
        wordType: optionalText(cells[5]),
      };
      return payload;
    }
    if (this.kind === 'kanji') {
      const strokeValue = Number(cells[5]);
      if (cells[5] && (!Number.isInteger(strokeValue) || strokeValue < 1)) {
        this.bulkErrors.push(`Dòng ${line}: số nét phải là số nguyên dương.`);
        return null;
      }
      const payload: KanjiPayload = {
        jlptLevelId: levelId,
        character: cells[0],
        hiragana: optionalText(cells[1]),
        onReading: optionalText(cells[2]),
        kunReading: optionalText(cells[3]),
        meaningVi: cells[4],
        strokeCount: cells[5] ? strokeValue : null,
        radical: optionalText(cells[6]),
      };
      return payload;
    }
    const payload: GrammarPayload = {
      jlptLevelId: levelId,
      title: cells[0],
      structureText: optionalText(cells[1]),
      meaningVi: cells[2],
      usageDetail: optionalText(cells[3]),
      similarPatterns: optionalText(cells[4]),
      distinctions: optionalText(cells[5]),
    };
    return payload;
  }

  private bulkPreview(payload: ContentPayload, line: number): BulkPreviewRow {
    if ('kanji' in payload) {
      return { line, title: payload.kanji || payload.hiragana, meaning: payload.meaningVi };
    }
    if ('character' in payload) {
      return { line, title: payload.character, meaning: payload.meaningVi };
    }
    return { line, title: payload.title, meaning: payload.meaningVi };
  }

  protected openEdit(item: ContentItem): void {
    this.editingId = item.id;
    this.editorError = '';
    this.form.reset({
      jlptLevelId: item.level.id,
      kanji: item.kanji ?? '',
      hiragana: item.hiragana ?? '',
      katakana: item.katakana ?? '',
      romaji: item.romaji ?? '',
      meaningVi: item.meaningVi ?? '',
      wordType: item.wordType ?? '',
      character: item.character ?? '',
      onReading: item.onReading ?? '',
      kunReading: item.kunReading ?? '',
      strokeCount: item.strokeCount ?? null,
      radical: item.radical ?? '',
      title: item.title ?? '',
      structureText: item.structureText ?? '',
      usageDetail: item.usageDetail ?? '',
      similarPatterns: item.similarPatterns ?? '',
      distinctions: item.distinctions ?? '',
    });
    this.updateValidators();
    this.editorOpen = true;
  }

  protected closeEditor(): void {
    if (!this.saving) {
      this.editorOpen = false;
      this.editorError = '';
    }
  }

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }
    const editingId = this.editingId;
    const payload = this.createPayload();
    if (!payload) {
      this.editorError = 'Hãy chọn cấp độ JLPT hợp lệ.';
      return;
    }

    this.saving = true;
    this.editorError = '';
    this.api.saveContent(this.kind, payload, this.editingId).subscribe({
      next: () => {
        this.saving = false;
        this.editorOpen = false;
        this.successMessage = editingId === null ? 'Đã thêm nội dung mới.' : 'Đã cập nhật nội dung.';
        this.loadItems();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.saving = false;
        this.editorError = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected deleteItem(item: ContentItem): void {
    const label = this.itemTitle(item);
    if (!window.confirm(`Xóa "${label}" khỏi danh sách?`)) {
      return;
    }
    this.api.deleteContent(this.kind, item.id).subscribe({
      next: () => {
        this.successMessage = 'Đã xóa nội dung.';
        if (this.items.length === 1 && this.page > 0) {
          this.page -= 1;
        }
        this.loadItems();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected itemTitle(item: ContentItem): string {
    if (this.kind === 'vocabulary') {
      return item.kanji || item.hiragana || item.katakana || 'Từ vựng';
    }
    return this.kind === 'kanji' ? item.character || 'Kanji' : item.title || 'Ngữ pháp';
  }

  protected itemReading(item: ContentItem): string {
    if (this.kind === 'vocabulary') {
      return [item.hiragana, item.romaji].filter(Boolean).join(' · ');
    }
    if (this.kind === 'kanji') {
      return [item.onReading && `On: ${item.onReading}`, item.kunReading && `Kun: ${item.kunReading}`]
        .filter(Boolean)
        .join(' · ');
    }
    return item.structureText || '';
  }

  protected itemDetails(item: ContentItem): string[] {
    if (this.kind === 'vocabulary') {
      return [item.wordType || 'Từ vựng'];
    }
    if (this.kind === 'kanji') {
      return [
        item.hiragana ? `Hiragana: ${item.hiragana}` : '',
        item.strokeCount ? `${item.strokeCount} nét` : '',
        item.radical ? `Bộ ${item.radical}` : '',
      ].filter(Boolean);
    }
    return [item.usageDetail || ''].filter(Boolean);
  }

  protected itemSymbol(item: ContentItem): string {
    return this.kind === 'vocabulary'
      ? (item.kanji || item.hiragana || 'あ').slice(0, 2)
      : this.kind === 'kanji' ? item.character || '漢' : '文';
  }

  protected trackItem(_index: number, item: ContentItem): number {
    return item.id;
  }

  private emptyForm(levelId: number) {
    return {
      jlptLevelId: levelId,
      kanji: '',
      hiragana: '',
      katakana: '',
      romaji: '',
      meaningVi: '',
      wordType: '',
      character: '',
      onReading: '',
      kunReading: '',
      strokeCount: null,
      radical: '',
      title: '',
      structureText: '',
      usageDetail: '',
      similarPatterns: '',
      distinctions: '',
    };
  }

  private updateValidators(): void {
    const requiredFields = new Set(this.fields.filter((field) => field.required).map((field) => field.key));
    for (const key of textFieldKeys) {
      const control = this.form.controls[key];
      control.setValidators(requiredFields.has(key) ? [Validators.required] : []);
      control.updateValueAndValidity({ emitEvent: false });
    }
  }

  private createPayload(): ContentPayload | null {
    const values = this.form.getRawValue();
    const jlptLevelId = values.jlptLevelId;
    if (jlptLevelId === null) {
      return null;
    }
    const optionalText = (value: string): string | null => value.trim() || null;

    switch (this.kind) {
      case 'vocabulary': {
        const payload: VocabularyPayload = {
          jlptLevelId,
          kanji: optionalText(values.kanji),
          hiragana: values.hiragana.trim(),
          katakana: optionalText(values.katakana),
          romaji: optionalText(values.romaji),
          meaningVi: values.meaningVi.trim(),
          wordType: optionalText(values.wordType),
        };
        return payload;
      }
      case 'kanji': {
        const payload: KanjiPayload = {
          jlptLevelId,
          character: values.character.trim(),
          hiragana: optionalText(values.hiragana),
          onReading: optionalText(values.onReading),
          kunReading: optionalText(values.kunReading),
          meaningVi: values.meaningVi.trim(),
          strokeCount: values.strokeCount,
          radical: optionalText(values.radical),
        };
        return payload;
      }
      case 'grammar': {
        const payload: GrammarPayload = {
          jlptLevelId,
          title: values.title.trim(),
          structureText: optionalText(values.structureText),
          meaningVi: values.meaningVi.trim(),
          usageDetail: optionalText(values.usageDetail),
          similarPatterns: optionalText(values.similarPatterns),
          distinctions: optionalText(values.distinctions),
        };
        return payload;
      }
    }
    return null;
  }
}
