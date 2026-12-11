package com.nihongomaster.dto.response;

public class AccountProfileResponse {
    private final Long id;
    private final String email;
    private final String fullName;
    private final JlptLevelResponse learningLevel;

    public AccountProfileResponse(Long id, String email, String fullName, JlptLevelResponse learningLevel) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.learningLevel = learningLevel;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public JlptLevelResponse getLearningLevel() {
        return learningLevel;
    }
}
