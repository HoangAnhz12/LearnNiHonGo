package com.nihongomaster.dto.request;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.util.List;

public class QuestionRequest {
    @NotBlank
    private String questionText;

    @NotBlank
    @Size(max = 30)
    private String questionType;

    private String explanation;

    @Positive
    private int points = 1;

    @NotEmpty
    @Valid
    private List<AnswerRequest> answers;

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public List<AnswerRequest> getAnswers() { return answers; }
    public void setAnswers(List<AnswerRequest> answers) { this.answers = answers; }
}
