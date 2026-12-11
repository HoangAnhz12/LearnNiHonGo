package com.nihongomaster.controller;

import com.nihongomaster.dto.request.VocabularyRequest;
import com.nihongomaster.dto.response.ApiResponse;
import com.nihongomaster.dto.response.PageResponse;
import com.nihongomaster.dto.response.VocabularyResponse;
import com.nihongomaster.service.ContentService;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vocabulary")
public class VocabularyController {
    private final ContentService contentService;

    public VocabularyController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<VocabularyResponse>>> search(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                contentService.vocabulary(level, keyword, pageable, principal.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VocabularyResponse>> getById(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.vocabularyById(id, principal.getUsername())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VocabularyResponse>> create(@Valid @RequestBody VocabularyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createVocabulary(request)));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<VocabularyResponse>>> createBulk(
            @Valid @Size(min = 1, max = 500) @RequestBody List<VocabularyRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createVocabularyBatch(requests)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VocabularyResponse>> update(
            @PathVariable Long id, @Valid @RequestBody VocabularyRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.updateVocabulary(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        contentService.deleteVocabulary(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }
}

