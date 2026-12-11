import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminApiService } from './admin-api.service';
import { AdminLevel, Quiz, QuizQuestion, QuizQuestionRequest } from './admin.models';
import { describeApiError } from '../core/content-api.service';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-admin-quizzes',
  styleUrl: './admin.scss',
  templateUrl: './admin-quizzes.component.html',
})
export class AdminQuizzesComponent {
  private readonly api = inject(AdminApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  protected quizzes: Quiz[] = [];
  protected levels: AdminLevel[] = [];
  protected questions: QuizQuestion[] = [];
  protected selectedQuiz: Quiz | null = null;
  protected editingQuizId: number | null = null;
  protected editingQuestionId: number | null = null;
  protected loading = true;
  protected savingQuiz = false;
  protected savingQuestion = false;
  protected errorMessage = '';
  protected successMessage = '';

  protected readonly quizForm = new FormGroup({
    jlptLevelId: new FormControl<number | null>(null),
    title: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
    description: new FormControl('', { nonNullable: true }),
    quizType: new FormControl('VOCABULARY', { nonNullable: true, validators: [Validators.required] }),
    section: new FormControl('', { nonNullable: true }),
    timeLimitSeconds: new FormControl<number | null>(null, Validators.min(1)),
    mockTest: new FormControl(false, { nonNullable: true }),
  });

  protected readonly questionForm = new FormGroup({
    questionText: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    explanation: new FormControl('', { nonNullable: true }),
    points: new FormControl(1, { nonNullable: true, validators: [Validators.required, Validators.min(1)] }),
    answerA: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    answerB: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    answerC: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    answerD: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    correctAnswer: new FormControl('A', { nonNullable: true, validators: [Validators.required] }),
  });

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getQuizzes().subscribe({
      next: (quizzes) => {
        this.quizzes = quizzes;
        this.api.getLevels().subscribe({
          next: (levels) => {
            this.levels = levels;
            this.loading = false;
            this.changeDetector.markForCheck();
          },
          error: (error: unknown) => this.failLoad(error),
        });
      },
      error: (error: unknown) => this.failLoad(error),
    });
  }

  protected editQuiz(quiz: Quiz): void {
    this.editingQuizId = quiz.id;
    this.quizForm.reset({
      jlptLevelId: quiz.jlptLevelId,
      title: quiz.title,
      description: quiz.description ?? '',
      quizType: quiz.quizType,
      section: quiz.section ?? '',
      timeLimitSeconds: quiz.timeLimitSeconds,
      mockTest: quiz.mockTest,
    });
  }

  protected cancelQuizEdit(): void {
    this.editingQuizId = null;
    this.quizForm.reset({
      jlptLevelId: null,
      title: '',
      description: '',
      quizType: 'VOCABULARY',
      section: '',
      timeLimitSeconds: null,
      mockTest: false,
    });
  }

  protected saveQuiz(): void {
    this.quizForm.markAllAsTouched();
    if (this.quizForm.invalid || this.savingQuiz) {
      return;
    }
    const values = this.quizForm.getRawValue();
    this.savingQuiz = true;
    this.errorMessage = '';
    this.successMessage = '';
    this.api.saveQuiz({
      ...values,
      description: values.description.trim() || null,
      section: values.section.trim() || null,
    }, this.editingQuizId).subscribe({
      next: (quiz) => {
        this.savingQuiz = false;
        this.successMessage = this.editingQuizId === null ? 'Đã tạo bài thi.' : 'Đã cập nhật bài thi.';
        this.cancelQuizEdit();
        this.load();
        this.selectQuiz(quiz);
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.savingQuiz = false;
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected removeQuiz(quiz: Quiz): void {
    if (!window.confirm(`Xóa bài thi "${quiz.title}"?`)) {
      return;
    }
    this.api.deleteQuiz(quiz.id).subscribe({
      next: () => {
        if (this.selectedQuiz?.id === quiz.id) {
          this.selectedQuiz = null;
          this.questions = [];
        }
        this.successMessage = 'Đã xóa bài thi.';
        this.load();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected selectQuiz(quiz: Quiz): void {
    this.selectedQuiz = quiz;
    this.questions = [];
    this.editingQuestionId = null;
    this.resetQuestionForm();
    this.errorMessage = '';
    this.api.getQuestions(quiz.id).subscribe({
      next: (questions) => {
        this.questions = questions;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected editQuestion(question: QuizQuestion): void {
    this.editingQuestionId = question.id;
    const answers = question.answers.map((answer) => answer.answerText);
    this.questionForm.reset({
      questionText: question.questionText,
      explanation: question.explanation ?? '',
      points: question.points,
      answerA: answers[0] ?? '',
      answerB: answers[1] ?? '',
      answerC: answers[2] ?? '',
      answerD: answers[3] ?? '',
      correctAnswer: String.fromCharCode(65 + Math.max(0, question.answers.findIndex((answer) => answer.correct))),
    });
  }

  protected cancelQuestionEdit(): void {
    this.editingQuestionId = null;
    this.resetQuestionForm();
  }

  protected saveQuestion(): void {
    this.questionForm.markAllAsTouched();
    if (!this.selectedQuiz || this.questionForm.invalid || this.savingQuestion) {
      return;
    }
    const quiz = this.selectedQuiz;
    const values = this.questionForm.getRawValue();
    const request: QuizQuestionRequest = {
      questionText: values.questionText.trim(),
      explanation: values.explanation.trim() || null,
      points: values.points,
      questionType: 'MULTIPLE_CHOICE',
      answers: [values.answerA, values.answerB, values.answerC, values.answerD].map(
        (answerText, index) => ({
          answerText: answerText.trim(),
          correct: String.fromCharCode(65 + index) === values.correctAnswer,
        }),
      ),
    };
    this.savingQuestion = true;
    this.errorMessage = '';
    this.api.saveQuestion(quiz.id, request, this.editingQuestionId).subscribe({
      next: () => {
        this.savingQuestion = false;
        this.successMessage = this.editingQuestionId === null ? 'Đã thêm câu hỏi.' : 'Đã cập nhật câu hỏi.';
        this.cancelQuestionEdit();
        this.selectQuiz(quiz);
        this.load();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.savingQuestion = false;
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  protected removeQuestion(question: QuizQuestion): void {
    if (!this.selectedQuiz || !window.confirm('Xóa câu hỏi này?')) {
      return;
    }
    const quiz = this.selectedQuiz;
    this.api.deleteQuestion(quiz.id, question.id).subscribe({
      next: () => {
        this.successMessage = 'Đã xóa câu hỏi.';
        this.selectQuiz(quiz);
        this.load();
      },
      error: (error: unknown) => {
        this.errorMessage = describeApiError(error);
        this.changeDetector.markForCheck();
      },
    });
  }

  private resetQuestionForm(): void {
    this.questionForm.reset({
      questionText: '',
      explanation: '',
      points: 1,
      answerA: '',
      answerB: '',
      answerC: '',
      answerD: '',
      correctAnswer: 'A',
    });
  }

  private failLoad(error: unknown): void {
    this.loading = false;
    this.errorMessage = describeApiError(error);
    this.changeDetector.markForCheck();
  }
}
