package com.nihongomaster.controller;

import com.nihongomaster.dto.request.KanjiRequest;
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
@RequestMapping("/api/kanji")
public class KanjiController {
    private final ContentService contentService;

    public KanjiController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<KanjiResponse>>> search(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                contentService.kanji(level, keyword, pageable, principal.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<KanjiResponse>> getById(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.kanjiById(id, principal.getUsername())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<KanjiResponse>> create(@Valid @RequestBody KanjiRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createKanji(request)));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<KanjiResponse>>> createBulk(
            @Valid @Size(min = 1, max = 500) @RequestBody List<KanjiRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(contentService.createKanjiBatch(requests)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<KanjiResponse>> update(
            @PathVariable Long id, @Valid @RequestBody KanjiRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(contentService.updateKanji(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        contentService.deleteKanji(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }
}

