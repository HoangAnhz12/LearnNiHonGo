package com.nihongomaster.dto.response;

import java.util.List;

public class AuthUserResponse {
    private final Long id;
    private final String email;
    private final String fullName;
    private final List<String> roles;

    public AuthUserResponse(Long id, String email, String fullName, List<String> roles) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.roles = roles;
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

    public List<String> getRoles() {
        return roles;
    }
}
