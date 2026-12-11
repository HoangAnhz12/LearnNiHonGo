import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { AccountEnvelope, AccountProfile, ProgressSummary } from './account.models';

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);

  getProfile(): Observable<AccountProfile> {
    return this.http.get<AccountEnvelope<AccountProfile>>('/api/account').pipe(map(unwrap));
  }

  updateProfile(profile: Pick<AccountProfile, 'fullName' | 'learningLevel'>): Observable<AccountProfile> {
    return this.http.put<AccountEnvelope<AccountProfile>>('/api/account', {
      fullName: profile.fullName,
      learningLevelId: profile.learningLevel?.id ?? null,
    }).pipe(map(unwrap));
  }

  getProgress(): Observable<ProgressSummary> {
    return this.http
      .get<AccountEnvelope<ProgressSummary>>('/api/account/progress')
      .pipe(map(unwrap));
  }
}

function unwrap<T>(response: AccountEnvelope<T>): T {
  if (!response.success) {
    throw new Error(response.message || 'Yêu cầu không thành công.');
  }
  return response.data;
}
