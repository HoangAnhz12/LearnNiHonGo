import { JlptLevel } from '../core/content.models';

export interface AccountProfile {
  id: number;
  email: string;
  fullName: string;
  learningLevel: JlptLevel | null;
}

export interface ProgressCategory {
  learned: number;
  total: number;
}

export interface ProgressSummary {
  vocabulary: ProgressCategory;
  kanji: ProgressCategory;
  grammar: ProgressCategory;
}

export interface AccountEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}
