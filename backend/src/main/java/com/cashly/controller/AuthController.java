package com.cashly.controller;

import com.cashly.dto.request.GoogleLoginRequest;
import com.cashly.dto.request.LoginRequest;
import com.cashly.dto.request.RegisterRequest;
import com.cashly.dto.request.UpdatePreferencesRequest;
import com.cashly.dto.response.AuthResponse;
import com.cashly.dto.response.UserResponse;
import com.cashly.service.AuthService;
import com.cashly.service.GoogleAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final GoogleAuthService googleAuthService;

    public AuthController(AuthService authService, GoogleAuthService googleAuthService) {
        this.authService = authService;
        this.googleAuthService = googleAuthService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/google")
    public AuthResponse googleLogin(@Valid @RequestBody GoogleLoginRequest request) {
        return googleAuthService.loginWithGoogle(request.getIdToken());
    }

    @GetMapping("/me")
    public UserResponse me() {
        return authService.getCurrentUser();
    }

    @PutMapping("/preferences")
    public UserResponse updatePreferences(@RequestBody UpdatePreferencesRequest request) {
        return authService.updatePreferences(request);
    }
}
