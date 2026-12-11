package com.nihongomaster.dto.response;

public class JlptLevelResponse {
    private final Long id;
    private final String code;
    private final String name;
    private final String description;

    public JlptLevelResponse(Long id, String code, String name, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}

