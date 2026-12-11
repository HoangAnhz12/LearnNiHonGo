import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ContentApiService } from './content-api.service';
import { ContentItem, PageResult, VocabularyPayload } from './content.models';

describe('ContentApiService', () => {
  let api: ContentApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(ContentApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('passes search, level, and pagination to the vocabulary endpoint', () => {
    const page: PageResult<ContentItem> = {
      items: [],
      page: 1,
      size: 12,
      totalElements: 13,
      totalPages: 2,
      last: true,
    };
    let response: PageResult<ContentItem> | undefined;

    api.getContent('vocabulary', {
      page: 1,
      size: 12,
      keyword: '学校',
      level: 'N5',
    }).subscribe((result) => {
      response = result;
    });

    const request = http.expectOne('/api/vocabulary?page=1&size=12&keyword=%E5%AD%A6%E6%A0%A1&level=N5');
    expect(request.request.method).toBe('GET');
    request.flush({ success: true, message: 'OK', data: page, timestamp: '' });
    expect(response).toEqual(page);
  });

  it('loads dashboard counts and JLPT levels in one request', () => {
    let result: unknown;

    api.getDashboard().subscribe((value) => (result = value));

    const request = http.expectOne('/api/dashboard');
    expect(request.request.method).toBe('GET');
    request.flush({
      success: true,
      message: 'OK',
      data: {
        levels: [],
        vocabularyCount: 10,
        kanjiCount: 5,
        grammarCount: 3,
      },
      timestamp: '',
    });

    expect(result).toEqual({
      levels: [],
      vocabularyCount: 10,
      kanjiCount: 5,
      grammarCount: 3,
    });

    let levels: unknown;
    api.getLevels().subscribe((value) => (levels = value));
    http.expectNone('/api/levels');
    expect(levels).toEqual([]);
  });

  it('shares the loaded JLPT levels between consumers', () => {
    const levels = [{ id: 1, code: 'N5', name: 'JLPT N5', description: '' }];
    let first: unknown;
    let second: unknown;

    api.getLevels().subscribe((value) => (first = value));
    api.getLevels().subscribe((value) => (second = value));

    const request = http.expectOne('/api/levels');
    request.flush({ success: true, message: 'OK', data: levels, timestamp: '' });

    expect(first).toEqual(levels);
    expect(second).toEqual(levels);
  });

  it('sends only the selected content payload when creating a word', () => {
    const payload: VocabularyPayload = {
      jlptLevelId: 1,
      kanji: '学校',
      hiragana: 'がっこう',
      katakana: null,
      romaji: 'gakkou',
      meaningVi: 'trường học',
      wordType: 'Danh từ',
    };

    api.saveContent('vocabulary', payload, null).subscribe();

    const request = http.expectOne('/api/vocabulary');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(payload);
    request.flush({
      success: true,
      message: 'Created',
      data: { id: 8, level: { id: 1, code: 'N5', name: 'Sơ cấp', description: '' }, ...payload },
      timestamp: '',
    });
  });
});
