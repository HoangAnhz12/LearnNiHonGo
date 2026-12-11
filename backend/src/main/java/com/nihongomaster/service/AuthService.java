package com.nihongomaster.service;

import com.nihongomaster.dto.request.RegisterRequest;
import com.nihongomaster.dto.response.AuthUserResponse;
import com.nihongomaster.entity.Role;
import com.nihongomaster.entity.User;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.EmailAlreadyExistsException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.repository.RoleRepository;
import com.nihongomaster.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SiteSettingsService siteSettingsService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       SiteSettingsService siteSettingsService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.siteSettingsService = siteSettingsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthUserResponse register(RegisterRequest request) {
        siteSettingsService.requireRegistrationOpen();
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthValidationException("Mật khẩu không được vượt quá 72 byte UTF-8");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));
        User user = new User(email, passwordEncoder.encode(request.getPassword()),
                request.getFullName().trim());
        user.getRoles().add(userRole);
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getUser(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        return toResponse(user);
    }

    public String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private AuthUserResponse toResponse(User user) {
        return new AuthUserResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getRoles().stream().map(Role::getName).sorted().collect(Collectors.toList()));
    }
}
