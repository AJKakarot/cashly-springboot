package com.cashly.service;

import com.cashly.config.GoogleProperties;
import com.cashly.dto.response.AuthResponse;
import com.cashly.entity.User;
import com.cashly.entity.UserPreference;
import com.cashly.exception.BadRequestException;
import com.cashly.exception.UnauthorizedException;
import com.cashly.repository.UserPreferenceRepository;
import com.cashly.repository.UserRepository;
import com.cashly.security.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
public class GoogleAuthService {

    private final GoogleProperties googleProperties;
    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final JwtService jwtService;
    private final EntityMapper mapper;

    public GoogleAuthService(GoogleProperties googleProperties,
                             UserRepository userRepository,
                             UserPreferenceRepository preferenceRepository,
                             JwtService jwtService,
                             EntityMapper mapper) {
        this.googleProperties = googleProperties;
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse loginWithGoogle(String idToken) {
        if (googleProperties.clientId() == null || googleProperties.clientId().isBlank()) {
            throw new BadRequestException("Google login is not configured on the server");
        }

        GoogleIdToken.Payload payload = verifyToken(idToken);
        String googleId = payload.getSubject();
        String email = payload.getEmail();
        if (email == null || email.isBlank()) {
            throw new UnauthorizedException("Google account has no email");
        }

        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");

        User user = userRepository.findByGoogleId(googleId)
                .orElseGet(() -> userRepository.findByEmailIgnoreCase(email)
                        .map(existing -> linkGoogleAccount(existing, googleId, name, picture))
                        .orElseGet(() -> createGoogleUser(googleId, email, name, picture)));

        UserPreference preference = preferenceRepository.findById(user.getId()).orElse(null);
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(mapper.toUserResponse(user, preference))
                .build();
    }

    private GoogleIdToken.Payload verifyToken(String idToken) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleProperties.clientId()))
                    .build();

            GoogleIdToken token = verifier.verify(idToken);
            if (token == null) {
                throw new UnauthorizedException("Invalid Google token");
            }
            return token.getPayload();
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new UnauthorizedException("Google token verification failed");
        }
    }

    private User linkGoogleAccount(User user, String googleId, String name, String picture) {
        user.setGoogleId(googleId);
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(name);
        }
        if (user.getProfileImage() == null || user.getProfileImage().isBlank()) {
            user.setProfileImage(picture);
        }
        return userRepository.save(user);
    }

    private User createGoogleUser(String googleId, String email, String name, String picture) {
        User user = User.builder()
                .googleId(googleId)
                .email(email.toLowerCase().trim())
                .name(name)
                .profileImage(picture)
                .build();
        userRepository.save(user);

        UserPreference preference = UserPreference.builder()
                .user(user)
                .defaultCurrency("INR")
                .build();
        preferenceRepository.save(preference);
        return user;
    }
}
