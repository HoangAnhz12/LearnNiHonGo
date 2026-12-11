package com.nihongomaster.service;

import com.nihongomaster.dto.request.AdminUserRequest;
import com.nihongomaster.dto.response.AdminSummaryResponse;
import com.nihongomaster.dto.response.AdminUserResponse;
import com.nihongomaster.dto.response.PageResponse;
import com.nihongomaster.entity.Role;
import com.nihongomaster.entity.User;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.repository.QuizRepository;
import com.nihongomaster.repository.RoleRepository;
import com.nihongomaster.repository.UserGrammarProgressRepository;
import com.nihongomaster.repository.UserKanjiProgressRepository;
import com.nihongomaster.repository.UserRepository;
import com.nihongomaster.repository.UserVocabularyProgressRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class AdminUserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserVocabularyProgressRepository vocabularyProgressRepository;
    private final UserKanjiProgressRepository kanjiProgressRepository;
    private final UserGrammarProgressRepository grammarProgressRepository;
    private final QuizRepository quizRepository;

    public AdminUserService(UserRepository userRepository,
                            RoleRepository roleRepository,
                            UserVocabularyProgressRepository vocabularyProgressRepository,
                            UserKanjiProgressRepository kanjiProgressRepository,
                            UserGrammarProgressRepository grammarProgressRepository,
                            QuizRepository quizRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.vocabularyProgressRepository = vocabularyProgressRepository;
        this.kanjiProgressRepository = kanjiProgressRepository;
        this.grammarProgressRepository = grammarProgressRepository;
        this.quizRepository = quizRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> users(String keyword, Pageable pageable) {
        Page<User> users = StringUtils.hasText(keyword)
                ? userRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                    keyword.trim(), keyword.trim(), pageable)
                : userRepository.findAll(pageable);
        return PageResponse.from(users.map(this::toResponse));
    }

    @Transactional
    public AdminUserResponse updateUser(Long id, String currentEmail, AdminUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        if (user.getEmail().equalsIgnoreCase(currentEmail)) {
            throw new AuthValidationException("Không thể thay đổi quyền hoặc trạng thái tài khoản đang đăng nhập");
        }

        String roleName = request.getRole().trim().toUpperCase(Locale.ROOT);
        if (!"ROLE_USER".equals(roleName) && !"ROLE_ADMIN".equals(roleName)) {
            throw new AuthValidationException("Vai trò không hợp lệ");
        }
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò"));
        boolean removingActiveAdmin = user.getRoles().stream()
                .anyMatch(existingRole -> "ROLE_ADMIN".equals(existingRole.getName()))
                && (!"ROLE_ADMIN".equals(roleName) || !request.isEnabled());
        if (removingActiveAdmin && userRepository.countByRoles_NameAndEnabledTrue("ROLE_ADMIN") <= 1) {
            throw new AuthValidationException("Cần giữ lại ít nhất một tài khoản ADMIN đang hoạt động");
        }
        user.getRoles().clear();
        user.getRoles().add(role);
        user.setEnabled(request.isEnabled());
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AdminSummaryResponse summary() {
        return new AdminSummaryResponse(
                userRepository.count(),
                userRepository.countByEnabledTrue(),
                userRepository.countByRoles_Name("ROLE_ADMIN"),
                userRepository.countByRoles_Name("ROLE_USER"),
                vocabularyProgressRepository.countByLearnedTrue(),
                kanjiProgressRepository.countByLearnedTrue(),
                grammarProgressRepository.countByLearnedTrue(),
                quizRepository.count());
    }

    private AdminUserResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .collect(Collectors.toList());
        String level = user.getLearningLevel() == null ? null : user.getLearningLevel().getCode();
        return new AdminUserResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.isEnabled(), roles, level, user.getCreatedAt());
    }
}
