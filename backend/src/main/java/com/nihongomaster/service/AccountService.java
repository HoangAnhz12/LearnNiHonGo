package com.nihongomaster.service;

import com.nihongomaster.dto.request.AccountProfileRequest;
import com.nihongomaster.dto.response.AccountProfileResponse;
import com.nihongomaster.dto.response.JlptLevelResponse;
import com.nihongomaster.entity.JlptLevel;
import com.nihongomaster.entity.User;
import com.nihongomaster.exception.ResourceNotFoundException;
import com.nihongomaster.mapper.EntityMapper;
import com.nihongomaster.repository.JlptLevelRepository;
import com.nihongomaster.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final UserRepository userRepository;
    private final JlptLevelRepository levelRepository;

    public AccountService(UserRepository userRepository, JlptLevelRepository levelRepository) {
        this.userRepository = userRepository;
        this.levelRepository = levelRepository;
    }

    @Transactional(readOnly = true)
    public AccountProfileResponse getProfile(String email) {
        return toResponse(findUser(email));
    }

    @Transactional
    public AccountProfileResponse updateProfile(String email, AccountProfileRequest request) {
        User user = findUser(email);
        user.setFullName(request.getFullName().trim());

        Long levelId = request.getLearningLevelId();
        if (levelId == null) {
            user.setLearningLevel(null);
        } else {
            JlptLevel level = levelRepository.findById(levelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp độ JLPT"));
            user.setLearningLevel(level);
        }
        return toResponse(userRepository.save(user));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
    }

    private AccountProfileResponse toResponse(User user) {
        JlptLevelResponse level = user.getLearningLevel() == null
                ? null
                : EntityMapper.toLevel(user.getLearningLevel());
        return new AccountProfileResponse(user.getId(), user.getEmail(), user.getFullName(), level);
    }
}
