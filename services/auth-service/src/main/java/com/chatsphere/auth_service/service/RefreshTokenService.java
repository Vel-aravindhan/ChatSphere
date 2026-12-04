package com.chatsphere.auth_service.service;

import com.chatsphere.auth_service.entity.AccountStatus;
import com.chatsphere.auth_service.entity.RefreshToken;
import com.chatsphere.auth_service.entity.User;
import com.chatsphere.auth_service.repository.RefreshTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private static final long REFRESH_TOKEN_EXPIRATION_DAYS = 7;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // Generate and save refresh token
    public String generateRefreshToken(User user) {

        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiryDate(
                LocalDateTime.now().plusDays(
                        REFRESH_TOKEN_EXPIRATION_DAYS
                )
        );
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // Validate refresh token
    public RefreshToken validateRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Refresh token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Refresh token not found"
                        )
                );

        if (refreshToken.isRevoked()) {
            throw new IllegalArgumentException(
                    "Refresh token has been revoked"
            );
        }

        if (!refreshToken.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Refresh token has expired"
            );
        }

        if (refreshToken.getUser().getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "User account is not active"
            );
        }

        return refreshToken;
    }

    // Revoke a refresh token record
    @Transactional
    public void revokeRefreshToken(RefreshToken refreshToken) {

        if (refreshToken == null) {
            throw new IllegalArgumentException(
                    "Refresh token record is required"
            );
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    // Revoke a refresh token using its raw value
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(refreshToken -> {
                    if (!refreshToken.isRevoked()) {
                        refreshToken.setRevoked(true);
                        refreshTokenRepository.save(refreshToken);
                    }
                });
    }

    // Revoke all refresh-token sessions belonging to a user
    @Transactional
    public void revokeAllRefreshTokens(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }

        for (RefreshToken token :
                refreshTokenRepository.findAllByUser(user)) {

            if (!token.isRevoked()) {
                token.setRevoked(true);
            }
        }

        refreshTokenRepository.flush();
    }

    // Hash refresh token using SHA-256
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to hash refresh token",
                    exception
            );
        }
    }
}
