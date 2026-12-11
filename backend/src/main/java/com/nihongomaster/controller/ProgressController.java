package com.nihongomaster.controller;

import com.nihongomaster.dto.request.SetLearnedRequest;
import com.nihongomaster.dto.response.ApiResponse;
import com.nihongomaster.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/{type}")
    public ResponseEntity<ApiResponse<Set<Long>>> learnedIds(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String type,
            @RequestParam(required = false) List<Long> ids) {
        return ResponseEntity.ok(ApiResponse.ok(
                progressService.learnedIds(principal.getUsername(), type, ids)));
    }

    @PutMapping("/{type}/{id}")
    public ResponseEntity<ApiResponse<Boolean>> setLearned(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String type,
            @PathVariable Long id,
            @Valid @RequestBody SetLearnedRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(progressService.setLearned(
                principal.getUsername(), type, id, request.getLearned())));
    }
}
