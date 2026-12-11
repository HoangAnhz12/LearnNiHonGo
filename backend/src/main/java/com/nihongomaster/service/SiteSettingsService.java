package com.nihongomaster.service;

import com.nihongomaster.dto.request.SiteSettingsRequest;
import com.nihongomaster.dto.response.SiteSettingsResponse;
import com.nihongomaster.entity.SiteSettings;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.repository.SiteSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class SiteSettingsService {
    private static final long SETTINGS_ID = 1L;
    private final SiteSettingsRepository repository;

    public SiteSettingsService(SiteSettingsRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public SiteSettingsResponse get() {
        return toResponse(findSettings());
    }

    @Transactional
    public SiteSettingsResponse update(SiteSettingsRequest request) {
        SiteSettings settings = findSettings();
        settings.setSiteName(request.getSiteName().trim());
        settings.setTagline(request.getTagline().trim());
        settings.setAnnouncement(trimToNull(request.getAnnouncement()));
        settings.setRegistrationOpen(request.isRegistrationOpen());
        String contactEmail = trimToNull(request.getContactEmail());
        settings.setContactEmail(contactEmail == null ? null : contactEmail.toLowerCase(Locale.ROOT));
        settings.setContactUrl(trimToNull(request.getContactUrl()));
        return toResponse(repository.save(settings));
    }

    @Transactional(readOnly = true)
    public void requireRegistrationOpen() {
        if (!findSettings().isRegistrationOpen()) {
            throw new AuthValidationException("Hiện tại website đã tạm đóng đăng ký tài khoản mới");
        }
    }

    private SiteSettings findSettings() {
        return repository.findById(SETTINGS_ID)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa cấu hình cài đặt website"));
    }

    private SiteSettingsResponse toResponse(SiteSettings settings) {
        return new SiteSettingsResponse(settings.getSiteName(), settings.getTagline(),
                settings.getAnnouncement(), settings.isRegistrationOpen(),
                settings.getContactEmail(), settings.getContactUrl());
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
