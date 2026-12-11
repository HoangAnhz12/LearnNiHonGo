import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, catchError, map, of, shareReplay, tap, throwError } from 'rxjs';
import { SiteSettings } from '../admin/admin.models';
import { ApiEnvelope } from './content.models';

@Injectable({ providedIn: 'root' })
export class SiteSettingsService {
  private readonly http = inject(HttpClient);
  private publicRequest?: Observable<SiteSettings>;
  readonly current = signal<SiteSettings | null>(null);

  loadPublic(): Observable<SiteSettings> {
    if (!this.publicRequest) {
      this.publicRequest = this.http.get<ApiEnvelope<SiteSettings>>('/api/site-settings').pipe(
        map((response) => this.unwrap(response)),
        tap((settings) => this.current.set(settings)),
        catchError((error: unknown) => {
          this.publicRequest = undefined;
          return throwError(() => error);
        }),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    }
    return this.publicRequest;
  }

  loadAdmin(): Observable<SiteSettings> {
    return this.http.get<ApiEnvelope<SiteSettings>>('/api/admin/settings').pipe(
      map((response) => this.unwrap(response)),
      tap((settings) => this.current.set(settings)),
    );
  }

  update(settings: SiteSettings): Observable<SiteSettings> {
    return this.http.put<ApiEnvelope<SiteSettings>>('/api/admin/settings', settings).pipe(
      map((response) => this.unwrap(response)),
      tap((saved) => {
        this.current.set(saved);
        this.publicRequest = of(saved).pipe(shareReplay({ bufferSize: 1, refCount: false }));
      }),
    );
  }

  private unwrap<T>(response: ApiEnvelope<T>): T {
    if (!response.success) {
      throw new Error(response.message || 'Yêu cầu không thành công.');
    }
    return response.data;
  }
}
