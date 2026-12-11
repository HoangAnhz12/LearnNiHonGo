import { JlptLevel, PageResult } from '../core/content.models';

export interface AdminSummary {
  totalUsers: number;
  enabledUsers: number;
  adminUsers: number;
  learnerUsers: number;
  vocabularyLearned: number;
  kanjiLearned: number;
  grammarLearned: number;
  quizzes: number;
}

export interface AdminUser {
  id: number;
  email: string;
  fullName: string;
  enabled: boolean;
  roles: string[];
  learningLevel: string | null;
  createdAt: string;
}

export interface AdminUserUpdate {
  role: 'ROLE_USER' | 'ROLE_ADMIN';
  enabled: boolean;
}

export interface SiteSettings {
  siteName: string;
  tagline: string;
  announcement: string | null;
  registrationOpen: boolean;
  contactEmail: string | null;
  contactUrl: string | null;
}

export interface Quiz {
  id: number;
  jlptLevelId: number | null;
  jlptLevelCode: string | null;
  title: string;
  description: string | null;
  quizType: string;
  section: string | null;
  timeLimitSeconds: number | null;
  mockTest: boolean;
  questionCount: number;
}

export interface QuizRequest {
  jlptLevelId: number | null;
  title: string;
  description: string | null;
  quizType: string;
  section: string | null;
  timeLimitSeconds: number | null;
  mockTest: boolean;
}

export interface QuizQuestion {
  id: number;
  questionText: string;
  questionType: string;
  explanation: string | null;
  points: number;
  answers: QuizAnswer[];
}

export interface QuizAnswer {
  id: number | null;
  answerText: string;
  correct: boolean;
}

export interface QuizQuestionRequest {
  questionText: string;
  questionType: string;
  explanation: string | null;
  points: number;
  answers: Array<Pick<QuizAnswer, 'answerText' | 'correct'>>;
}

export type AdminUserPage = PageResult<AdminUser>;
export type AdminLevel = JlptLevel;
