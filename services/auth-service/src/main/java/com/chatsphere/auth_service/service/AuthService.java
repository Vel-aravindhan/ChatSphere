package com.chatsphere.auth_service.service;

import com.chatsphere.auth_service.dto.AccountDetailsResponse;
import com.chatsphere.auth_service.dto.LoginRequest;
import com.chatsphere.auth_service.dto.LoginResponse;
import com.chatsphere.auth_service.dto.RegisterRequest;

import com.chatsphere.auth_service.entity.AccountStatus;
import com.chatsphere.auth_service.entity.PasswordResetToken;
import com.chatsphere.auth_service.entity.RefreshToken;
import com.chatsphere.auth_service.entity.User;

import com.chatsphere.auth_service.repository.UserRepository;
import com.chatsphere.auth_service.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenService passwordResetTokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            PasswordResetTokenService passwordResetTokenService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.passwordResetTokenService = passwordResetTokenService;
    }

    // 1. Check username availability
    public boolean checkUsernameAvailability(String username) {
        return !userRepository.existsByUsername(username);
    }

    // 2. Check email availability
    public boolean checkEmailAvailability(String email) {
        return !userRepository.existsByEmail(email);
    }

    // 3. Encode password using BCrypt
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }

    // 4. Verify raw password against stored BCrypt hash
    public boolean verifyPassword(
            String rawPassword,
            String encodedPassword
    ) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    // 5. Register a new user
    @Transactional
    public User registerUser(RegisterRequest request) {

        if (!checkUsernameAvailability(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (!checkEmailAvailability(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encodePassword(request.getPassword()));
        user.setStatus(AccountStatus.ACTIVE);

        return userRepository.save(user);
    }

    // 6. Authenticate user credentials
    public void authenticateUser(LoginRequest request) {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                );

        authenticationManager.authenticate(authentication);
    }

    // 7. Login user and generate both tokens
    @Transactional
    public LoginResponse loginUser(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsernameOrEmail(),
                                request.getPassword()
                        )
                );

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated user not found"
                        )
                );

        String accessToken =
                jwtService.generateAccessToken(user.getUsername(), user.getId());

        String refreshToken =
                refreshTokenService.generateRefreshToken(user);

        return new LoginResponse(
                accessToken,
                refreshToken,
                900000
        );
    }

    // 8. Refresh access token and rotate refresh token
    @Transactional
    public LoginResponse refreshAccessToken(String rawRefreshToken) {

        RefreshToken existingToken =
                refreshTokenService.validateRefreshToken(rawRefreshToken);

        User user = existingToken.getUser();

        refreshTokenService.revokeRefreshToken(existingToken);

        String newAccessToken =
                jwtService.generateAccessToken(user.getUsername(), user.getId());

        String newRefreshToken =
                refreshTokenService.generateRefreshToken(user);

        return new LoginResponse(
                newAccessToken,
                newRefreshToken,
                900000
        );
    }

    // 9. Logout user
    @Transactional
    public void logoutUser(String rawRefreshToken) {

        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }

    // 10. Change user's password
    @Transactional
    public void changePassword(
            String username,
            String currentPassword,
            String newPassword
    ) {

        User user = findUserByUsername(username);

        if (!verifyPassword(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (verifyPassword(newPassword, user.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(encodePassword(newPassword));

        userRepository.save(user);

        // Invalidate existing login sessions after password change
        refreshTokenService.revokeAllRefreshTokens(user);
    }

    // Supporting method: Generate a password reset token
    @Transactional
    public String requestPasswordReset(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found"
                        )
                );

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        return passwordResetTokenService.generateResetToken(user);
    }

    // 11. Reset password using a valid reset token
    @Transactional
    public void resetPassword(
            String rawResetToken,
            String newPassword
    ) {

        PasswordResetToken resetToken =
                passwordResetTokenService.validateResetToken(
                        rawResetToken
                );

        User user = resetToken.getUser();

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        if (verifyPassword(newPassword, user.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(encodePassword(newPassword));

        userRepository.save(user);

        passwordResetTokenService.markTokenAsUsed(resetToken);

        // Invalidate all existing refresh-token sessions
        refreshTokenService.revokeAllRefreshTokens(user);
    }

    // 12. Get account details without exposing password
    @Transactional(readOnly = true)
    public AccountDetailsResponse getAccountDetails(String username) {

        User user = findUserByUsername(username);

        return new AccountDetailsResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    // 13. Update account status
    @Transactional
    public void updateAccountStatus(
            String username,
            AccountStatus newStatus
    ) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Account status is required"
            );
        }

        User user = findUserByUsername(username);

        user.setStatus(newStatus);

        userRepository.save(user);

        if (newStatus != AccountStatus.ACTIVE) {
            refreshTokenService.revokeAllRefreshTokens(user);
        }
    }

    // 14. Deactivate account
    @Transactional
    public void deactivateAccount(String username) {

        User user = findUserByUsername(username);

        if (user.getStatus() == AccountStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Account is already deactivated"
            );
        }

        user.setStatus(AccountStatus.INACTIVE);

        userRepository.save(user);

        refreshTokenService.revokeAllRefreshTokens(user);
    }

    // 15. Lock account
    @Transactional
    public void lockAccount(String username) {

        User user = findUserByUsername(username);

        if (user.getStatus() == AccountStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Cannot lock an inactive account"
            );
        }

        if (user.getStatus() == AccountStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Account is already locked"
            );
        }

        user.setStatus(AccountStatus.BLOCKED);

        userRepository.save(user);

        refreshTokenService.revokeAllRefreshTokens(user);
    }

    // 16. Unlock account
    @Transactional
    public void unlockAccount(String username) {

        User user = findUserByUsername(username);

        if (user.getStatus() != AccountStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Account is not locked"
            );
        }

        user.setStatus(AccountStatus.ACTIVE);

        userRepository.save(user);
    }

    // 17. Check account status
    @Transactional(readOnly = true)
    public AccountStatus checkAccountStatus(String username) {

        User user = findUserByUsername(username);

        return user.getStatus();
    }

    // Shared helper method to find a user
    private User findUserByUsername(String username) {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"
                        )
                );
    }
}