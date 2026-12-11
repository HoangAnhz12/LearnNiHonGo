package com.nihongomaster.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "quizzes")
public class Quiz extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jlpt_level_id")
    private JlptLevel jlptLevel;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "quiz_type", nullable = false, length = 30)
    private String quizType;

    @Column(length = 30)
    private String section;

    @Column(name = "time_limit_seconds")
    private Integer timeLimitSeconds;

    @Column(name = "is_mock_test", nullable = false)
    private boolean mockTest;

    public Quiz() {
    }

    public Long getId() { return id; }
    public JlptLevel getJlptLevel() { return jlptLevel; }
    public void setJlptLevel(JlptLevel jlptLevel) { this.jlptLevel = jlptLevel; }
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
