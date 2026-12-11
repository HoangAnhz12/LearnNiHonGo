package com.nihongomaster.controller;

import com.nihongomaster.dto.request.AccountProfileRequest;
import com.nihongomaster.dto.response.AccountProfileResponse;
import com.nihongomaster.dto.response.ApiResponse;
import com.nihongomaster.dto.response.ProgressSummaryResponse;
import com.nihongomaster.service.AccountService;
import com.nihongomaster.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accountService;
    private final ProgressService progressService;

    public AccountController(AccountService accountService, ProgressService progressService) {
        this.accountService = accountService;
        this.progressService = progressService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<AccountProfileResponse>> profile(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.getProfile(principal.getUsername())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<AccountProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AccountProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                accountService.updateProfile(principal.getUsername(), request)));
    }

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<ProgressSummaryResponse>> progress(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(progressService.summary(principal.getUsername())));
    }
}
