package com.nihongomaster.service;

import com.nihongomaster.dto.request.RegisterRequest;
import com.nihongomaster.dto.response.AuthUserResponse;
import com.nihongomaster.entity.Role;
import com.nihongomaster.entity.User;
import com.nihongomaster.exception.AuthValidationException;
import com.nihongomaster.exception.EmailAlreadyExistsException;
import com.nihongomaster.repository.RoleRepository;
import com.nihongomaster.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private SiteSettingsService siteSettingsService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, roleRepository, siteSettingsService, passwordEncoder);
    }

    @Test
    void registerNormalizesEmailHashesPasswordAndAssignsUserRole() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(" Learner@Example.com ");
        request.setPassword("password123");
        request.setFullName("  Người học  ");
        Role role = new Role("ROLE_USER");

        when(userRepository.existsByEmail("learner@example.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthUserResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("learner@example.com", savedUser.getEmail());
        assertEquals("bcrypt-hash", savedUser.getPasswordHash());
        assertEquals("Người học", savedUser.getFullName());
        assertEquals(1, savedUser.getRoles().size());
        assertEquals(role, savedUser.getRoles().iterator().next());
        assertEquals("learner@example.com", response.getEmail());
        assertEquals("ROLE_USER", response.getRoles().get(0));
    }

    @Test
    void registerRejectsAnEmailThatIsAlreadyInUse() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("learner@example.com");
        request.setPassword("password123");
        request.setFullName("Người học");
        when(userRepository.existsByEmail("learner@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));
    }

    @Test
    void registerRejectsPasswordsOverTheBcryptUtf8Limit() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("learner@example.com");
        request.setPassword(new String(new char[25]).replace('\0', '日'));
        request.setFullName("Người học");
        when(userRepository.existsByEmail("learner@example.com")).thenReturn(false);

        assertThrows(AuthValidationException.class, () -> authService.register(request));
    }
}
