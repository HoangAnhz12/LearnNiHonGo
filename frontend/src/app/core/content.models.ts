export type ContentKind = 'vocabulary' | 'kanji' | 'grammar';

export interface ApiEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface JlptLevel {
  id: number;
  code: string;
  name: string;
  description: string;
}

export interface DashboardSummary {
  levels: JlptLevel[];
  vocabularyCount: number;
  kanjiCount: number;
  grammarCount: number;
}

export interface PageResult<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface ContentItem {
  id: number;
  level: JlptLevel;
  learned?: boolean;
  kanji?: string | null;
  hiragana?: string | null;
  katakana?: string | null;
  romaji?: string | null;
  meaningVi?: string | null;
  wordType?: string | null;
  character?: string | null;
  onReading?: string | null;
  kunReading?: string | null;
  strokeCount?: number | null;
  radical?: string | null;
  title?: string | null;
  structureText?: string | null;
  usageDetail?: string | null;
  similarPatterns?: string | null;
  distinctions?: string | null;
}

export interface ContentQuery {
  page: number;
  size: number;
  keyword: string;
  level: string;
}

export interface VocabularyPayload {
  jlptLevelId: number;
  kanji: string | null;
  hiragana: string;
  katakana: string | null;
  romaji: string | null;
  meaningVi: string;
  wordType: string | null;
}

export interface KanjiPayload {
  jlptLevelId: number;
  character: string;
  hiragana: string | null;
  onReading: string | null;
  kunReading: string | null;
  meaningVi: string;
  strokeCount: number | null;
  radical: string | null;
}

export interface GrammarPayload {
  jlptLevelId: number;
  title: string;
  structureText: string | null;
  meaningVi: string;
  usageDetail: string | null;
  similarPatterns: string | null;
  distinctions: string | null;
}

export type ContentPayload = VocabularyPayload | KanjiPayload | GrammarPayload;
