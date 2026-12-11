import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map, of, shareReplay, tap } from 'rxjs';
import {
  ApiEnvelope,
  ContentItem,
  ContentKind,
  ContentPayload,
  ContentQuery,
  DashboardSummary,
  JlptLevel,
  PageResult,
} from './content.models';

function unwrap<T>(response: ApiEnvelope<T>): T {
  if (!response.success) {
    throw new Error(response.message || 'Yêu cầu không thành công.');
  }
  return response.data;
}

export function describeApiError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const message = (error.error as { message?: unknown } | null)?.message;
    if (typeof message === 'string' && message.trim()) {
      return message;
    }
    return error.status
      ? `Không thể kết nối máy chủ (HTTP ${error.status}).`
      : 'Không thể kết nối máy chủ. Hãy kiểm tra backend và thử lại.';
  }
  return error instanceof Error ? error.message : 'Đã xảy ra lỗi không xác định.';
}

@Injectable({ providedIn: 'root' })
export class ContentApiService {
  private readonly http = inject(HttpClient);
  private levelsRequest?: Observable<JlptLevel[]>;

  getLevels(): Observable<JlptLevel[]> {
    if (!this.levelsRequest) {
      this.levelsRequest = this.http
        .get<ApiEnvelope<JlptLevel[]>>('/api/levels')
        .pipe(map(unwrap), shareReplay({ bufferSize: 1, refCount: false }));
    }
    return this.levelsRequest;
  }

  getDashboard(): Observable<DashboardSummary> {
    return this.http
      .get<ApiEnvelope<DashboardSummary>>('/api/dashboard')
      .pipe(
        map(unwrap),
        tap((dashboard) => {
          this.levelsRequest = of(dashboard.levels).pipe(
            shareReplay({ bufferSize: 1, refCount: false }),
          );
        }),
      );
  }

  invalidateLevels(): void {
    this.levelsRequest = undefined;
  }

  getContent(kind: ContentKind, query: ContentQuery): Observable<PageResult<ContentItem>> {
    let params = new HttpParams()
      .set('page', query.page)
      .set('size', query.size);

    if (query.keyword) {
      params = params.set('keyword', query.keyword);
    }
    if (query.level) {
      params = params.set('level', query.level);
    }

    return this.http
      .get<ApiEnvelope<PageResult<ContentItem>>>(`/api/${kind}`, { params })
      .pipe(map(unwrap));
  }

  saveContent(
    kind: ContentKind,
    payload: ContentPayload,
    id: number | null,
  ): Observable<ContentItem> {
    const url = id === null ? `/api/${kind}` : `/api/${kind}/${id}`;
    const request = id === null
      ? this.http.post<ApiEnvelope<ContentItem>>(url, payload)
      : this.http.put<ApiEnvelope<ContentItem>>(url, payload);
    return request.pipe(map(unwrap));
  }

  createContentBatch(kind: ContentKind, payloads: ContentPayload[]): Observable<ContentItem[]> {
    return this.http
      .post<ApiEnvelope<ContentItem[]>>(`/api/${kind}/bulk`, payloads)
      .pipe(map(unwrap));
  }

  deleteContent(kind: ContentKind, id: number): Observable<void> {
    return this.http
      .delete<ApiEnvelope<null>>(`/api/${kind}/${id}`)
      .pipe(map(unwrap), map(() => undefined));
  }
}
