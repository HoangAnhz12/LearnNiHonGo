package com.nihongomaster.controller;

import com.nihongomaster.dto.request.GrammarRequest;
import com.nihongomaster.dto.response.*;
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
@RequestMapping("/api/grammar")
public class GrammarController {
    private final ContentService contentService;

    public GrammarController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<GrammarResponse>>> search(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                contentService.grammar(level, keyword, pageable, principal.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GrammarResponse>> getById(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.grammarById(id, principal.getUsername())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GrammarResponse>> create(@Valid @RequestBody GrammarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createGrammar(request)));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<GrammarResponse>>> createBulk(
            @Valid @Size(min = 1, max = 500) @RequestBody List<GrammarRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createGrammarBatch(requests)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GrammarResponse>> update(
            @PathVariable Long id, @Valid @RequestBody GrammarRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.updateGrammar(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        contentService.deleteGrammar(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }
}

