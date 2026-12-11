package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class AccountProfileRequest {
    @NotBlank
    @Size(max = 100)
    private String fullName;
    private Long learningLevelId;

    public AccountProfileRequest() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Long getLearningLevelId() {
        return learningLevelId;
    }

    public void setLearningLevelId(Long learningLevelId) {
        this.learningLevelId = learningLevelId;
    }
}
