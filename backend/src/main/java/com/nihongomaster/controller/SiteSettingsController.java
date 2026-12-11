package com.nihongomaster.controller;

import com.nihongomaster.dto.response.ApiResponse;
import com.nihongomaster.dto.response.SiteSettingsResponse;
import com.nihongomaster.service.SiteSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site-settings")
public class SiteSettingsController {
    private final SiteSettingsService service;

    public SiteSettingsController(SiteSettingsService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> get() {
        return ResponseEntity.ok(ApiResponse.ok(service.get()));
    }
}
