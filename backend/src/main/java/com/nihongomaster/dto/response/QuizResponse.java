package com.nihongomaster.dto.response;

public class QuizResponse {
    private final Long id;
    private final Long jlptLevelId;
    private final String jlptLevelCode;
    private final String title;
    private final String description;
    private final String quizType;
    private final String section;
    private final Integer timeLimitSeconds;
    private final boolean mockTest;
    private final long questionCount;

    public QuizResponse(Long id, Long jlptLevelId, String jlptLevelCode, String title,
                        String description, String quizType, String section, Integer timeLimitSeconds,
                        boolean mockTest, long questionCount) {
        this.id = id;
        this.jlptLevelId = jlptLevelId;
        this.jlptLevelCode = jlptLevelCode;
        this.title = title;
        this.description = description;
        this.quizType = quizType;
        this.section = section;
        this.timeLimitSeconds = timeLimitSeconds;
        this.mockTest = mockTest;
        this.questionCount = questionCount;
    }

    public Long getId() { return id; }
    public Long getJlptLevelId() { return jlptLevelId; }
    public String getJlptLevelCode() { return jlptLevelCode; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getQuizType() { return quizType; }
    public String getSection() { return section; }
    public Integer getTimeLimitSeconds() { return timeLimitSeconds; }
    public boolean isMockTest() { return mockTest; }
    public long getQuestionCount() { return questionCount; }
}
