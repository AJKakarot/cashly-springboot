package com.cashly.service;

import com.cashly.dto.request.RegisterRequest;
import com.cashly.exception.BadRequestException;
import com.cashly.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void registerAndLogin_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@cashly.com");
        request.setPassword("secret123");
        request.setName("Test User");

        var registerResponse = authService.register(request);
        assertNotNull(registerResponse.getToken());
        assertEquals("test@cashly.com", registerResponse.getUser().getEmail());

        var loginRequest = new com.cashly.dto.request.LoginRequest();
        loginRequest.setEmail("test@cashly.com");
        loginRequest.setPassword("secret123");

        var loginResponse = authService.login(loginRequest);
        assertNotNull(loginResponse.getToken());
    }

    @Test
    void register_duplicateEmail_throws() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("dup@cashly.com");
        request.setPassword("secret123");

        authService.register(request);
        assertThrows(BadRequestException.class, () -> authService.register(request));
        assertEquals(1, userRepository.findByEmailIgnoreCase("dup@cashly.com").stream().count());
    }
}
