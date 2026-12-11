package com.nihongomaster.service;

import com.nihongomaster.dto.request.AnswerRequest;
import com.nihongomaster.dto.request.QuestionRequest;
import com.nihongomaster.dto.request.QuizRequest;
import com.nihongomaster.dto.response.QuestionResponse;
import com.nihongomaster.dto.response.QuizResponse;
import com.nihongomaster.entity.Answer;
import com.nihongomaster.entity.JlptLevel;
import com.nihongomaster.entity.Question;
import com.nihongomaster.entity.Quiz;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.repository.AnswerRepository;
import com.nihongomaster.repository.JlptLevelRepository;
import com.nihongomaster.repository.QuestionRepository;
import com.nihongomaster.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminQuizService {
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final JlptLevelRepository levelRepository;

    public AdminQuizService(QuizRepository quizRepository,
                            QuestionRepository questionRepository,
                            AnswerRepository answerRepository,
                            JlptLevelRepository levelRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.levelRepository = levelRepository;
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> quizzes() {
        return quizRepository.findAllByOrderByIdDesc().stream()
                .map(quiz -> toQuizResponse(quiz, questionRepository.countByQuiz_Id(quiz.getId())))
                .collect(Collectors.toList());
    }

    @Transactional
    public QuizResponse saveQuiz(Long id, QuizRequest request) {
        Quiz quiz = id == null
                ? new Quiz()
                : quizRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));
        JlptLevel level = request.getJlptLevelId() == null
                ? null
                : levelRepository.findById(request.getJlptLevelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
        quiz.setJlptLevel(level);
        quiz.setTitle(request.getTitle().trim());
        quiz.setDescription(trimToNull(request.getDescription()));
        quiz.setQuizType(request.getQuizType().trim().toUpperCase());
        quiz.setSection(trimToNull(request.getSection()));
        quiz.setTimeLimitSeconds(request.getTimeLimitSeconds());
        quiz.setMockTest(request.isMockTest());
        Quiz saved = quizRepository.save(quiz);
        return toQuizResponse(saved, questionRepository.countByQuiz_Id(saved.getId()));
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));
        if (quizRepository.hasResults(id)) {
            throw new AuthValidationException("Không thể xóa bài thi đã có kết quả; hãy giữ lại lịch sử học tập");
        }
        quizRepository.delete(quiz);
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> questions(Long quizId) {
        requireQuiz(quizId);
        return questionRepository.findByQuiz_IdOrderByIdAsc(quizId).stream()
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public QuestionResponse saveQuestion(Long quizId, Long questionId, QuestionRequest request) {
        Quiz quiz = requireQuiz(quizId);
        validateAnswers(request.getAnswers());
        Question question;
        if (questionId == null) {
            question = new Question();
        } else {
            question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));
            if (question.getQuiz() == null || !quizId.equals(question.getQuiz().getId())) {
                throw new ResourceNotFoundException("Câu hỏi không thuộc bài thi này");
            }
        }
        question.setQuiz(quiz);
        question.setJlptLevel(quiz.getJlptLevel());
        question.setQuestionText(request.getQuestionText().trim());
        question.setQuestionType(request.getQuestionType().trim().toUpperCase());
        question.setExplanation(trimToNull(request.getExplanation()));
        question.setPoints(request.getPoints());
        Question savedQuestion = questionRepository.save(question);

        answerRepository.deleteByQuestion_Id(savedQuestion.getId());
        List<Answer> answers = request.getAnswers().stream()
                .map(answerRequest -> toAnswer(savedQuestion, answerRequest))
                .collect(Collectors.toList());
        answerRepository.saveAll(answers);
        return toQuestionResponse(savedQuestion, answers);
    }

    @Transactional
    public void deleteQuestion(Long quizId, Long questionId) {
        requireQuiz(quizId);
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));
        if (question.getQuiz() == null || !quizId.equals(question.getQuiz().getId())) {
            throw new ResourceNotFoundException("Câu hỏi không thuộc bài thi này");
        }
        answerRepository.deleteByQuestion_Id(questionId);
        questionRepository.delete(question);
    }

    private Quiz requireQuiz(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));
    }

    private void validateAnswers(List<AnswerRequest> answers) {
        if (answers == null || answers.size() < 2) {
            throw new AuthValidationException("Mỗi câu hỏi cần ít nhất hai đáp án");
        }
        long correctAnswers = answers.stream().filter(AnswerRequest::isCorrect).count();
        if (correctAnswers != 1) {
            throw new AuthValidationException("Mỗi câu hỏi phải có đúng một đáp án đúng");
        }
    }

    private Answer toAnswer(Question question, AnswerRequest request) {
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setAnswerText(request.getAnswerText().trim());
        answer.setCorrect(request.isCorrect());
        return answer;
    }

    private QuizResponse toQuizResponse(Quiz quiz, long questionCount) {
        JlptLevel level = quiz.getJlptLevel();
        return new QuizResponse(quiz.getId(), level == null ? null : level.getId(),
                level == null ? null : level.getCode(), quiz.getTitle(), quiz.getDescription(),
                quiz.getQuizType(), quiz.getSection(), quiz.getTimeLimitSeconds(),
                quiz.isMockTest(), questionCount);
    }

    private QuestionResponse toQuestionResponse(Question question) {
        return toQuestionResponse(question, answerRepository.findByQuestion_IdOrderByIdAsc(question.getId()));
    }

    private QuestionResponse toQuestionResponse(Question question, List<Answer> answers) {
        List<QuestionResponse.Answer> responses = answers.stream()
                .map(answer -> new QuestionResponse.Answer(
                        answer.getId(), answer.getAnswerText(), answer.isCorrect()))
                .collect(Collectors.toList());
        return new QuestionResponse(question.getId(), question.getQuestionText(),
                question.getQuestionType(), question.getExplanation(), question.getPoints(), responses);
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
