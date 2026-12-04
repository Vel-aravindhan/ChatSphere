package com.chatsphere.auth_service.service;

import com.chatsphere.auth_service.entity.PasswordResetToken;
import com.chatsphere.auth_service.entity.User;
import com.chatsphere.auth_service.repository.PasswordResetTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository repository;

    private static final long RESET_TOKEN_EXPIRATION_MINUTES = 15;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetTokenService(
            PasswordResetTokenRepository repository
    ) {
        this.repository = repository;
    }

    // Generate and store a password reset token
    @Transactional
    public String generateResetToken(User user) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUser(user);
        resetToken.setTokenHash(hashToken(rawToken));
        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(
                        RESET_TOKEN_EXPIRATION_MINUTES
                )
        );
        resetToken.setUsed(false);

        repository.save(resetToken);

        return rawToken;
    }

    // Validate a password reset token
    public PasswordResetToken validateResetToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Password reset token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = repository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid password reset token"
                        )
                );

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException(
                    "Password reset token has already been used"
            );
        }

        if (!resetToken.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Password reset token has expired"
            );
        }

        return resetToken;
    }

    // Mark a reset token as used
    @Transactional
    public void markTokenAsUsed(PasswordResetToken resetToken) {

        resetToken.setUsed(true);
        repository.save(resetToken);
    }

    // Hash token using SHA-256
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to hash password reset token",
                    exception
            );
        }
    }
}
