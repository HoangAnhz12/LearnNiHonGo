import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ProgressService } from './progress.service';

describe('ProgressService', () => {
  let progress: ProgressService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    progress = TestBed.inject(ProgressService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads learned item ids for the selected content type', () => {
    let result: Set<number> | undefined;

    progress.getLearnedIds('kanji', [4, 8]).subscribe((ids) => (result = ids));

    const request = http.expectOne('/api/progress/kanji?ids=4&ids=8');
    expect(request.request.method).toBe('GET');
    request.flush({
      success: true,
      message: 'OK',
      data: [8],
      timestamp: '',
    });

    expect(result).toEqual(new Set([8]));
  });

  it('updates the learned state for one content item', () => {
    let result: boolean | undefined;

    progress.setLearned('grammar', 12, true).subscribe((learned) => (result = learned));

    const request = http.expectOne('/api/progress/grammar/12');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ learned: true });
    request.flush({
      success: true,
      message: 'OK',
      data: true,
      timestamp: '',
    });

    expect(result).toBe(true);
  });
});
