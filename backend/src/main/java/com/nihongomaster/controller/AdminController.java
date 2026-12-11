package com.nihongomaster.controller;

import com.nihongomaster.dto.request.AdminUserRequest;
import com.nihongomaster.dto.request.JlptLevelRequest;
import com.nihongomaster.dto.request.QuestionRequest;
import com.nihongomaster.dto.request.QuizRequest;
import com.nihongomaster.dto.request.SiteSettingsRequest;
import com.nihongomaster.dto.response.*;
import com.nihongomaster.service.AdminLevelService;
import com.nihongomaster.service.AdminQuizService;
import com.nihongomaster.service.AdminUserService;
import com.nihongomaster.service.SiteSettingsService;
import javax.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminUserService userService;
    private final AdminLevelService levelService;
    private final AdminQuizService quizService;
    private final SiteSettingsService settingsService;

    public AdminController(AdminUserService userService,
                           AdminLevelService levelService,
                           AdminQuizService quizService,
                           SiteSettingsService settingsService) {
        this.userService = userService;
        this.levelService = levelService;
        this.quizService = quizService;
        this.settingsService = settingsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AdminSummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.ok(userService.summary()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<AdminUserResponse>>> users(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(userService.users(keyword, pageable)));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateUser(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.updateUser(id, principal.getUsername(), request)));
    }

    @GetMapping("/levels")
    public ResponseEntity<ApiResponse<List<JlptLevelResponse>>> levels() {
        return ResponseEntity.ok(ApiResponse.ok(levelService.levels()));
    }

    @PostMapping("/levels")
    public ResponseEntity<ApiResponse<JlptLevelResponse>> createLevel(
            @Valid @RequestBody JlptLevelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(levelService.create(request)));
    }

    @PutMapping("/levels/{id}")
    public ResponseEntity<ApiResponse<JlptLevelResponse>> updateLevel(
            @PathVariable Long id, @Valid @RequestBody JlptLevelRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(levelService.update(id, request)));
    }

    @DeleteMapping("/levels/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLevel(@PathVariable Long id) {
        levelService.delete(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }

    @GetMapping("/quizzes")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> quizzes() {
        return ResponseEntity.ok(ApiResponse.ok(quizService.quizzes()));
    }

    @PostMapping("/quizzes")
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(@Valid @RequestBody QuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(quizService.saveQuiz(null, request)));
    }

    @PutMapping("/quizzes/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(
            @PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(quizService.saveQuiz(id, request)));
    }

    @DeleteMapping("/quizzes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }

    @GetMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> questions(@PathVariable Long quizId) {
        return ResponseEntity.ok(ApiResponse.ok(quizService.questions(quizId)));
    }

    @PostMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<ApiResponse<QuestionResponse>> createQuestion(
            @PathVariable Long quizId, @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(quizService.saveQuestion(quizId, null, request)));
    }

    @PutMapping("/quizzes/{quizId}/questions/{questionId}")
    public ResponseEntity<ApiResponse<QuestionResponse>> updateQuestion(
            @PathVariable Long quizId,
            @PathVariable Long questionId,
            @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(quizService.saveQuestion(quizId, questionId, request)));
    }

    @DeleteMapping("/quizzes/{quizId}/questions/{questionId}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @PathVariable Long quizId, @PathVariable Long questionId) {
        quizService.deleteQuestion(quizId, questionId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Deleted", null, java.time.LocalDateTime.now()));
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> settings() {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.get()));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> updateSettings(
            @Valid @RequestBody SiteSettingsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.update(request)));
    }
}
