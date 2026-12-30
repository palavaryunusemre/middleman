package com.middleman.business.concretes;

import java.time.Instant;
import java.util.Locale;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.middleman.business.abstracts.AuthService;
import com.middleman.dataAccess.RefreshTokenRepository;
import com.middleman.dataAccess.UserRepository;
import com.middleman.dto.AuthDto.*;
import com.middleman.entities.RefreshToken;
import com.middleman.enums.Role;
import com.middleman.entities.User;
import com.middleman.services.JwtService;
import com.middleman.utilities.exception.BadRequestException;
import com.middleman.utilities.exception.ResourceNotFoundException;
import com.middleman.utilities.exception.UnauthorizedException;

import static com.middleman.config.Messages.*;

@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;
    private String dummyHash;

    @PostConstruct
    void initDummyHash() {
        this.dummyHash = passwordEncoder.encode("dummy-password");
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        Locale locale = Locale.of("tr","TR");
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new BadRequestException(EMAIL_ALREADY_EXISTS);
        }
        User user = users.save(User.builder()
                .email(email)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim().toUpperCase(locale))
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build());
        return toResponse(user);
    }

    @Override
    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email())).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user == null || !matches) {
            throw new BadCredentialsException(UNAUTHORIZED);
        }
        return issueTokens(user);
    }

    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public TokenResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokens.findByTokenHash(jwt.hash(request.refreshToken()))
                .orElseThrow(() -> new UnauthorizedException(INVALID_REFRESH_TOKEN));

        if (stored.isRevoked()) {
            // An already-rotated token is being replayed: assume it leaked, end all sessions.
            refreshTokens.revokeAllByUserId(stored.getUser().getId());
            throw new UnauthorizedException(INVALID_REFRESH_TOKEN);
        }
        if (stored.isExpired()) {
            throw new UnauthorizedException(INVALID_REFRESH_TOKEN);
        }

        stored.setRevokedAt(Instant.now());
        return issueTokens(stored.getUser());
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokens.findByTokenHash(jwt.hash(request.refreshToken()))
                .filter(t -> !t.isRevoked())
                .ifPresent(t -> t.setRevokedAt(Instant.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return users.findById(userId).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));
    }

    private TokenResponse issueTokens(User user) {
        String rawRefresh = jwt.generateRefreshTokenValue();
        refreshTokens.save(RefreshToken.builder()
                .user(user)
                .tokenHash(jwt.hash(rawRefresh))
                .expiresAt(jwt.refreshTokenExpiry())
                .build());
        return new TokenResponse(jwt.generateAccessToken(user), rawRefresh, "Bearer", jwt.accessTokenTtlSeconds());
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole().name());
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
