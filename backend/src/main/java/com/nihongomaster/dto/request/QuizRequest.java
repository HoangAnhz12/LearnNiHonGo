package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

public class QuizRequest {
    private Long jlptLevelId;

    @NotBlank
    @Size(max = 255)
    private String title;

    private String description;

    @NotBlank
    @Size(max = 30)
    private String quizType;

    @Size(max = 30)
    private String section;

    @Positive
    private Integer timeLimitSeconds;

    private boolean mockTest;

    public Long getJlptLevelId() { return jlptLevelId; }
    public void setJlptLevelId(Long jlptLevelId) { this.jlptLevelId = jlptLevelId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getQuizType() { return quizType; }
    public void setQuizType(String quizType) { this.quizType = quizType; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public Integer getTimeLimitSeconds() { return timeLimitSeconds; }
    public void setTimeLimitSeconds(Integer timeLimitSeconds) { this.timeLimitSeconds = timeLimitSeconds; }
    public boolean isMockTest() { return mockTest; }
    public void setMockTest(boolean mockTest) { this.mockTest = mockTest; }
}
