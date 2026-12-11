import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import {
  AdminLevel,
  AdminSummary,
  AdminUser,
  AdminUserPage,
  AdminUserUpdate,
  Quiz,
  QuizQuestion,
  QuizQuestionRequest,
  QuizRequest,
} from './admin.models';
import { ApiEnvelope } from '../core/content.models';
import { SiteSettingsService } from '../core/site-settings.service';
import { SiteSettings } from './admin.models';

@Injectable({ providedIn: 'root' })
export class AdminApiService {
  private readonly http = inject(HttpClient);
  private readonly settings = inject(SiteSettingsService);

  getSummary(): Observable<AdminSummary> {
    return this.request(this.http.get<ApiEnvelope<AdminSummary>>('/api/admin/summary'));
  }

  getUsers(page: number, size: number, keyword: string): Observable<AdminUserPage> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    return this.request(this.http.get<ApiEnvelope<AdminUserPage>>('/api/admin/users', { params }));
  }

  updateUser(id: number, update: AdminUserUpdate): Observable<AdminUser> {
    return this.request(this.http.put<ApiEnvelope<AdminUser>>(`/api/admin/users/${id}`, update));
  }

  getLevels(): Observable<AdminLevel[]> {
    return this.request(this.http.get<ApiEnvelope<AdminLevel[]>>('/api/admin/levels'));
  }

  createLevel(level: Omit<AdminLevel, 'id'>): Observable<AdminLevel> {
    return this.request(this.http.post<ApiEnvelope<AdminLevel>>('/api/admin/levels', level));
  }

  updateLevel(id: number, level: Omit<AdminLevel, 'id'>): Observable<AdminLevel> {
    return this.request(this.http.put<ApiEnvelope<AdminLevel>>(`/api/admin/levels/${id}`, level));
  }

  deleteLevel(id: number): Observable<void> {
    return this.request(this.http.delete<ApiEnvelope<null>>(`/api/admin/levels/${id}`)).pipe(
      map(() => undefined),
    );
  }

  getQuizzes(): Observable<Quiz[]> {
    return this.request(this.http.get<ApiEnvelope<Quiz[]>>('/api/admin/quizzes'));
  }

  saveQuiz(quiz: QuizRequest, id: number | null): Observable<Quiz> {
    const request = id === null
      ? this.http.post<ApiEnvelope<Quiz>>('/api/admin/quizzes', quiz)
      : this.http.put<ApiEnvelope<Quiz>>(`/api/admin/quizzes/${id}`, quiz);
    return this.request(request);
  }

  deleteQuiz(id: number): Observable<void> {
    return this.request(this.http.delete<ApiEnvelope<null>>(`/api/admin/quizzes/${id}`)).pipe(
      map(() => undefined),
    );
  }

  getQuestions(quizId: number): Observable<QuizQuestion[]> {
    return this.request(this.http.get<ApiEnvelope<QuizQuestion[]>>(
      `/api/admin/quizzes/${quizId}/questions`,
    ));
  }

  saveQuestion(quizId: number, request: QuizQuestionRequest, questionId: number | null) {
    const url = `/api/admin/quizzes/${quizId}/questions`;
    const result = questionId === null
      ? this.http.post<ApiEnvelope<QuizQuestion>>(url, request)
      : this.http.put<ApiEnvelope<QuizQuestion>>(`${url}/${questionId}`, request);
    return this.request(result);
  }

  deleteQuestion(quizId: number, questionId: number): Observable<void> {
    return this.request(this.http.delete<ApiEnvelope<null>>(
      `/api/admin/quizzes/${quizId}/questions/${questionId}`,
    )).pipe(map(() => undefined));
  }

  loadSettings(): Observable<SiteSettings> {
    return this.settings.loadAdmin();
  }

  saveSettings(settings: SiteSettings): Observable<SiteSettings> {
    return this.settings.update(settings);
  }

  private request<T>(request: Observable<ApiEnvelope<T>>): Observable<T> {
    return request.pipe(map((response) => {
      if (!response.success) {
        throw new Error(response.message || 'Yêu cầu không thành công.');
      }
      return response.data;
    }));
  }
}
