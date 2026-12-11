package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;

public class AdminUserRequest {
    @NotBlank
    private String role;

    private boolean enabled;

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
