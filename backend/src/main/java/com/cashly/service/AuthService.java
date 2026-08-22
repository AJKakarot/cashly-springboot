package com.cashly.service;

import com.cashly.dto.request.LoginRequest;
import com.cashly.dto.request.RegisterRequest;
import com.cashly.dto.request.UpdatePreferencesRequest;
import com.cashly.dto.response.AuthResponse;
import com.cashly.dto.response.UserResponse;
import com.cashly.entity.User;
import com.cashly.entity.UserPreference;
import com.cashly.exception.BadRequestException;
import com.cashly.exception.ResourceNotFoundException;
import com.cashly.exception.UnauthorizedException;
import com.cashly.repository.UserPreferenceRepository;
import com.cashly.repository.UserRepository;
import com.cashly.security.JwtService;
import com.cashly.security.SecurityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EntityMapper mapper;

    public AuthService(UserRepository userRepository,
                       UserPreferenceRepository preferenceRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       EntityMapper mapper) {
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .build();
        userRepository.save(user);

        UserPreference preference = UserPreference.builder()
                .user(user)
                .defaultCurrency("INR")
                .build();
        preferenceRepository.save(preference);

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(mapper.toUserResponse(user, preference))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        UserPreference preference = preferenceRepository.findById(user.getId()).orElse(null);
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(mapper.toUserResponse(user, preference))
                .build();
    }

    public UserResponse getCurrentUser() {
        UUID userId = SecurityUtils.currentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserPreference preference = preferenceRepository.findById(userId).orElse(null);
        return mapper.toUserResponse(user, preference);
    }

    @Transactional
    public UserResponse updatePreferences(UpdatePreferencesRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserPreference preference = preferenceRepository.findById(userId)
                .orElseGet(() -> UserPreference.builder().user(user).defaultCurrency("INR").build());

        if (request.getMonthlyBudget() != null) {
            preference.setMonthlyBudget(request.getMonthlyBudget());
        }
        if (request.getDefaultCurrency() != null && !request.getDefaultCurrency().isBlank()) {
            preference.setDefaultCurrency(request.getDefaultCurrency());
        }

        preferenceRepository.save(preference);
        return mapper.toUserResponse(user, preference);
    }
}
