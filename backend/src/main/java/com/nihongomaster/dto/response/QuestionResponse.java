package com.nihongomaster.dto.response;

import java.util.List;

public class QuestionResponse {
    private final Long id;
    private final String questionText;
    private final String questionType;
    private final String explanation;
    private final int points;
    private final List<Answer> answers;

    public QuestionResponse(Long id, String questionText, String questionType, String explanation,
                            int points, List<Answer> answers) {
        this.id = id;
        this.questionText = questionText;
        this.questionType = questionType;
        this.explanation = explanation;
        this.points = points;
        this.answers = answers;
    }

    public Long getId() { return id; }
    public String getQuestionText() { return questionText; }
    public String getQuestionType() { return questionType; }
    public String getExplanation() { return explanation; }
    public int getPoints() { return points; }
    public List<Answer> getAnswers() { return answers; }

    public static class Answer {
        private final Long id;
        private final String answerText;
        private final boolean correct;

        public Answer(Long id, String answerText, boolean correct) {
            this.id = id;
            this.answerText = answerText;
            this.correct = correct;
        }

        public Long getId() { return id; }
        public String getAnswerText() { return answerText; }
        public boolean isCorrect() { return correct; }
    }
}
