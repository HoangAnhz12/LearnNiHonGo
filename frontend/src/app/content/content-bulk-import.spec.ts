import { By } from '@angular/platform-browser';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { BehaviorSubject, of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../auth/auth.service';
import { ContentApiService } from '../core/content-api.service';
import { ProgressService } from '../account/progress.service';
import { ContentPageComponent } from './content-page.component';

describe('ContentPageComponent bulk import', () => {
  let fixture: ComponentFixture<ContentPageComponent>;
  let createContentBatch: ReturnType<typeof vi.fn>;
  let routeData: BehaviorSubject<{ kind: string; managementMode: boolean }>;

  beforeEach(async () => {
    routeData = new BehaviorSubject<{ kind: string; managementMode: boolean }>({
      kind: 'vocabulary',
      managementMode: true,
    });
    createContentBatch = vi.fn().mockReturnValue(of([
      { id: 21 },
      { id: 22 },
    ]));
    await TestBed.configureTestingModule({
      imports: [ContentPageComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            data: routeData,
            paramMap: of(convertToParamMap({})),
            queryParamMap: of(convertToParamMap({})),
          },
        },
        {
          provide: ContentApiService,
          useValue: {
            getLevels: () => of([
              { id: 5, code: 'N5', name: 'Sơ cấp', description: '' },
            ]),
            getContent: () => of({
              items: [],
              page: 0,
              size: 12,
              totalElements: 0,
              totalPages: 0,
              last: true,
            }),
            createContentBatch,
          },
        },
        { provide: ProgressService, useValue: {} },
        {
          provide: AuthService,
          useValue: { currentUser: () => ({ id: 1, roles: ['ROLE_ADMIN'] }) },
        },
      ],
    }).compileComponents();
  });

  async function openImportDialog(kind: 'vocabulary' | 'kanji' | 'grammar' = 'vocabulary'): Promise<HTMLTextAreaElement> {
    routeData.next({ kind, managementMode: true });
    fixture = TestBed.createComponent(ContentPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    fixture.debugElement.query(By.css('.bulk-import-button')).triggerEventHandler('click');
    fixture.detectChanges();
    const textarea = fixture.nativeElement.querySelector('.bulk-data-field textarea') as HTMLTextAreaElement | null;
    if (!textarea) {
      throw new Error(fixture.nativeElement.textContent);
    }
    return textarea;
  }

  it('previews and sends multiple tab-separated vocabulary rows in one request', async () => {
    const textarea = await openImportDialog();
    textarea.value = [
      '学校\tがっこう\t\tgakkou\ttrường học\tDanh từ',
      '先生\tせんせい\t\tsensei\tgiáo viên\tDanh từ',
    ].join('\n');
    textarea.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.bulk-import-summary')?.textContent).toContain('Hợp lệ: 2 dòng');
    (fixture.nativeElement.querySelector('.save-button') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(createContentBatch).toHaveBeenCalledWith('vocabulary', [
      {
        jlptLevelId: 5,
        kanji: '学校',
        hiragana: 'がっこう',
        katakana: null,
        romaji: 'gakkou',
        meaningVi: 'trường học',
        wordType: 'Danh từ',
      },
      {
        jlptLevelId: 5,
        kanji: '先生',
        hiragana: 'せんせい',
        katakana: null,
        romaji: 'sensei',
        meaningVi: 'giáo viên',
        wordType: 'Danh từ',
      },
    ]);
  });

  it('blocks the batch when a row is missing a required field', async () => {
    const textarea = await openImportDialog();
    textarea.value = '学校\tがっこう\t\tgakkou\t\tDanh từ';
    textarea.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.bulk-errors')?.textContent).toContain('Dòng 1');
    expect((fixture.nativeElement.querySelector('.save-button') as HTMLButtonElement).disabled).toBe(true);
    expect(createContentBatch).not.toHaveBeenCalled();
  });

  it('maps Kanji columns to a batch request', async () => {
    const textarea = await openImportDialog('kanji');
    textarea.value = '学\tがく\tガク\tまなぶ\thọc\t8\t子';
    textarea.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    (fixture.nativeElement.querySelector('.save-button') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(createContentBatch).toHaveBeenCalledWith('kanji', [{
      jlptLevelId: 5,
      character: '学',
      hiragana: 'がく',
      onReading: 'ガク',
      kunReading: 'まなぶ',
      meaningVi: 'học',
      strokeCount: 8,
      radical: '子',
    }]);
  });

  it('maps grammar columns to a batch request', async () => {
    const textarea = await openImportDialog('grammar');
    textarea.value = '～があります\tN + があります\tCó tồn tại\tMô tả\t\t';
    textarea.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    (fixture.nativeElement.querySelector('.save-button') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(createContentBatch).toHaveBeenCalledWith('grammar', [{
      jlptLevelId: 5,
      title: '～があります',
      structureText: 'N + があります',
      meaningVi: 'Có tồn tại',
      usageDetail: 'Mô tả',
      similarPatterns: null,
      distinctions: null,
    }]);
  });
});
