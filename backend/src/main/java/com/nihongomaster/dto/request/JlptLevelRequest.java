package com.nihongomaster.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class JlptLevelRequest {
    @NotBlank
    @Size(max = 3)
    private String code;

    @NotBlank
    @Size(max = 50)
    private String name;

    @Size(max = 255)
    private String description;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
