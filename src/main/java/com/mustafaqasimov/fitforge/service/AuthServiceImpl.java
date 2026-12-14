package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.LoginRequest;
import com.mustafaqasimov.fitforge.dto.request.RegisterRequest;
import com.mustafaqasimov.fitforge.dto.response.AuthResponse;
import com.mustafaqasimov.fitforge.dto.response.AuthResult;
import com.mustafaqasimov.fitforge.entity.entities.RefreshTokens;
import com.mustafaqasimov.fitforge.entity.entities.RevokedAccessToken;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.enums.Role;
import com.mustafaqasimov.fitforge.exception.error.InvalidCredentialsException;
import com.mustafaqasimov.fitforge.exception.error.ResourceAlreadyExistsException;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.mapper.UserMapper;
import com.mustafaqasimov.fitforge.repository.RefreshTokenRepository;
import com.mustafaqasimov.fitforge.repository.RevokedAccessTokenRepository;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.security.JwtProperties;
import com.mustafaqasimov.fitforge.security.TokenHasher;
import com.mustafaqasimov.fitforge.service.interfaces.AuthService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final UserMapper userMapper;
    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public AuthResult register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailAndActiveStatus(normalizedEmail, ActiveStatus.ACTIVE)) {
            throw new ResourceAlreadyExistsException("Email is already registered.");
        }

        String prehashedPassword = TokenHasher.sha256Base64(request.getPassword());
        User user = User.builder()
                .userName(request.getUserName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(prehashedPassword))
                .role(Role.USER)
                .activeStatus(ActiveStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        meterRegistry.counter("fitforge.auth.register").increment();
        return issueTokenPair(savedUser, UUID.randomUUID());
    }

    @Override
    @Transactional
    public AuthResult login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailAndActiveStatus(normalizedEmail, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        String prehashedPassword = TokenHasher.sha256Base64(request.getPassword());
        if (!passwordEncoder.matches(prehashedPassword, user.getPassword())) {
            // Transparently migrate legacy BCrypt(rawPassword) hashes created before SHA-256 prehash
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                user.setPassword(passwordEncoder.encode(prehashedPassword));
                userRepository.save(user);
            } else {
                throw new InvalidCredentialsException("Invalid email or password.");
            }
        }

        meterRegistry.counter("fitforge.auth.login").increment();
        return issueTokenPair(user, UUID.randomUUID());
    }

    @Override
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidCredentialsException("Refresh token is missing.");
        }

        String tokenHash = TokenHasher.sha256(rawRefreshToken);
        RefreshTokens existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token."));

        Instant now = Instant.now();
        if (existing.isRevoked()) {
            log.warn("Refresh token reuse detected for family {}", existing.getFamilyId());
            refreshTokenRepository.revokeFamily(existing.getFamilyId(), now);
            throw new InvalidCredentialsException("Refresh token has been revoked.");
        }

        if (existing.getExpiresAt().isBefore(now)) {
            existing.revoke(now);
            throw new InvalidCredentialsException("Refresh token has expired.");
        }

        User user = existing.getUser();
        if (user.getActiveStatus() != ActiveStatus.ACTIVE) {
            throw new InvalidCredentialsException("User account is inactive.");
        }

        existing.revoke(now);
        return issueTokenPair(user, existing.getFamilyId());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken, String bearerToken, Long userId) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String tokenHash = TokenHasher.sha256(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                if (token.getUser().getId().equals(userId)) {
                    refreshTokenRepository.revokeFamily(token.getFamilyId(), Instant.now());
                }
            });
        }

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            jwtService.verify(bearerToken.substring(7)).ifPresent(decoded -> {
                String jti = decoded.getId();
                if (jti != null && !revokedAccessTokenRepository.existsByJti(jti)) {
                    revokedAccessTokenRepository.save(RevokedAccessToken.builder()
                            .jti(jti)
                            .expiresAt(decoded.getExpiresAtAsInstant() != null
                                    ? decoded.getExpiresAtAsInstant()
                                    : Instant.now().plus(jwtProperties.getAccessTokenTtl()))
                            .build());
                }
            });
        }
    }

    @Override
    @Transactional
    public void logoutAll(Long userId) {
        User user = userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setTokenVersion((user.getTokenVersion() != null ? user.getTokenVersion() : 0) + 1);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    private AuthResult issueTokenPair(User user, UUID familyId) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = generateOpaqueToken();
        Instant expiresAt = Instant.now().plus(jwtProperties.getRefreshTokenTtl());

        RefreshTokens refreshTokenEntity = RefreshTokens.builder()
                .user(user)
                .familyId(familyId)
                .tokenHash(TokenHasher.sha256(rawRefreshToken))
                .expiresAt(expiresAt)
                .activeStatus(ActiveStatus.ACTIVE)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        AuthResponse response = AuthResponse.builder()
                .user(userMapper.toUserResponse(user))
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.accessTokenTtlSeconds())
                .build();

        return new AuthResult(response, rawRefreshToken, jwtProperties.getRefreshTokenTtl());
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
