package com.nihongomaster.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AdminUserResponse {
    private final Long id;
    private final String email;
    private final String fullName;
    private final boolean enabled;
    private final List<String> roles;
    private final String learningLevel;
    private final LocalDateTime createdAt;

    public AdminUserResponse(Long id, String email, String fullName, boolean enabled,
                             List<String> roles, String learningLevel, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.enabled = enabled;
        this.roles = roles;
        this.learningLevel = learningLevel;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public boolean isEnabled() { return enabled; }
    public List<String> getRoles() { return roles; }
    public String getLearningLevel() { return learningLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
