package com.nihongomaster.controller;

import com.nihongomaster.dto.response.ApiResponse;
import com.nihongomaster.dto.response.JlptLevelResponse;
import com.nihongomaster.service.ContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/levels")
public class LevelController {
    private final ContentService contentService;

    public LevelController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JlptLevelResponse>>> getLevels() {
        return ResponseEntity.ok(ApiResponse.ok(contentService.levels()));
    }
}

