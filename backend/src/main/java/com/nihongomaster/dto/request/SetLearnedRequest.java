package com.nihongomaster.dto.request;

import javax.validation.constraints.NotNull;

public class SetLearnedRequest {
    @NotNull
    private Boolean learned;

    public SetLearnedRequest() {
    }

    public Boolean getLearned() {
        return learned;
    }

    public void setLearned(Boolean learned) {
        this.learned = learned;
    }
}
