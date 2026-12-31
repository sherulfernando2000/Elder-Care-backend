package com.esu.eldercare.service;

import com.esu.eldercare.dto.AuthResponse;
import com.esu.eldercare.dto.RegisterRequest;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.UserRepository;
import com.esu.eldercare.security.JwtService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for AuthService.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository       userRepository;
    @Mock AuthenticationManager authManager;
    @Mock JwtService           jwtService;

    AuthService sut;

    @BeforeEach
    void setUp() {
        sut = new AuthService(userRepository, new BCryptPasswordEncoder(), authManager, jwtService);
    }

    @Test
    void register_newUser_returnsToken() {
        given(userRepository.existsByUsername("alice")).willReturn(false);
        given(userRepository.existsByEmail("alice@test.com")).willReturn(false);
        given(userRepository.save(any())).willAnswer(inv -> {
            User u = inv.getArgument(0);
            u = User.builder().id(1L).username(u.getUsername())
                    .email(u.getEmail()).password(u.getPassword())
                    .fullName(u.getFullName()).role(u.getRole()).build();
            return u;
        });
        given(jwtService.generateToken(any())).willReturn("mock-jwt-token");

        RegisterRequest req = new RegisterRequest();
        req.setUsername("alice");
        req.setEmail("alice@test.com");
        req.setPassword("password");
        req.setFullName("Alice Smith");
        req.setRole(Role.SENIOR);

        AuthResponse resp = sut.register(req);

        assertThat(resp.getToken()).isEqualTo("mock-jwt-token");
        assertThat(resp.getUsername()).isEqualTo("alice");
        assertThat(resp.getRole()).isEqualTo("SENIOR");
    }

    @Test
    void register_duplicateUsername_throwsException() {
        given(userRepository.existsByUsername("bob")).willReturn(true);

        RegisterRequest req = new RegisterRequest();
        req.setUsername("bob");
        req.setEmail("bob@test.com");
        req.setPassword("password");
        req.setFullName("Bob Jones");
        req.setRole(Role.CAREGIVER);

        assertThatThrownBy(() -> sut.register(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username already taken");
    }
}
