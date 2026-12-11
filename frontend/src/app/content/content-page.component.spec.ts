import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { of, Subject } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { ContentApiService } from '../core/content-api.service';
import { ContentItem, PageResult } from '../core/content.models';
import { ProgressService } from '../account/progress.service';
import { ContentPageComponent } from './content-page.component';

describe('ContentPageComponent', () => {
  let response: Subject<PageResult<ContentItem>>;
  let fixture: ComponentFixture<ContentPageComponent>;

  beforeEach(async () => {
    response = new Subject<PageResult<ContentItem>>();
    await TestBed.configureTestingModule({
      imports: [ContentPageComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            data: of({ kind: 'kanji' }),
            paramMap: of(convertToParamMap({})),
            queryParamMap: of(convertToParamMap({})),
          },
        },
        {
          provide: ContentApiService,
          useValue: {
            getLevels: () => of([]),
            getContent: () => response.asObservable(),
          },
        },
        { provide: ProgressService, useValue: {} },
        { provide: AuthService, useValue: { currentUser: () => null } },
      ],
    }).compileComponents();
  });

  it('renders the loaded Kanji without waiting for another user interaction', async () => {
    fixture = TestBed.createComponent(ContentPageComponent);
    fixture.autoDetectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('.state-card')?.textContent).toContain('Đang tải kanji');

    response.next({
      items: [{
        id: 1,
        level: { id: 1, code: 'N5', name: 'Sơ cấp', description: '' },
        character: '学',
        meaningVi: 'học',
        learned: false,
      }],
      page: 0,
      size: 12,
      totalElements: 1,
      totalPages: 1,
      last: true,
    });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('.item-card h2')?.textContent).toContain('学');
    expect(fixture.nativeElement.querySelector('.state-card')).toBeNull();
  });
});
