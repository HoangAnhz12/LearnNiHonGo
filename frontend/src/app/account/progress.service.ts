import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map, of } from 'rxjs';
import { ContentKind } from '../core/content.models';
import { AccountEnvelope } from './account.models';

@Injectable({ providedIn: 'root' })
export class ProgressService {
  private readonly http = inject(HttpClient);

  getLearnedIds(kind: ContentKind, ids: number[]): Observable<Set<number>> {
    if (ids.length === 0) {
      return of(new Set<number>());
    }

    let params = new HttpParams();
    for (const id of ids) {
      params = params.append('ids', id);
    }
    return this.http
      .get<AccountEnvelope<number[]>>(`/api/progress/${kind}`, { params })
      .pipe(map((response) => new Set(unwrap(response))));
  }

  setLearned(kind: ContentKind, id: number, learned: boolean): Observable<boolean> {
    return this.http
      .put<AccountEnvelope<boolean>>(`/api/progress/${kind}/${id}`, { learned })
      .pipe(map(unwrap));
  }
}

function unwrap<T>(response: AccountEnvelope<T>): T {
  if (!response.success) {
    throw new Error(response.message || 'Yêu cầu không thành công.');
  }
  return response.data;
}
