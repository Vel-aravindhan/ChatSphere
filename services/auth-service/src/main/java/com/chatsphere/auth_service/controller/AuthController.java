
package com.chatsphere.auth_service.controller;

import com.chatsphere.auth_service.dto.AccountDetailsResponse;
import com.chatsphere.auth_service.dto.LoginRequest;
import com.chatsphere.auth_service.dto.LoginResponse;
import com.chatsphere.auth_service.dto.RegisterRequest;

import com.chatsphere.auth_service.entity.AccountStatus;
import com.chatsphere.auth_service.entity.User;

import com.chatsphere.auth_service.service.AuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ==========================================
    // 1. USER REGISTRATION
    // ==========================================

    @PostMapping("/register")
    public ResponseEntity<AccountDetailsResponse> registerUser(@Valid @RequestBody RegisterRequest request) {

        User user = authService.registerUser(request);

        AccountDetailsResponse response =
                authService.getAccountDetails(user.getUsername());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // 2. CHECK USERNAME AVAILABILITY
    // ==========================================

    @GetMapping("/check-username")
    public ResponseEntity<AvailabilityResponse> checkUsername(
            @RequestParam
            @NotBlank(message = "Username is required")
            String username
    ) {

        boolean available =
                authService.checkUsernameAvailability(username);

        return ResponseEntity.ok(
                new AvailabilityResponse(available)
        );
    }

    // ==========================================
    // 3. CHECK EMAIL AVAILABILITY
    // ==========================================

    @GetMapping("/check-email")
    public ResponseEntity<AvailabilityResponse> checkEmail(
            @RequestParam
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email
    ) {

        boolean available =
                authService.checkEmailAvailability(email);

        return ResponseEntity.ok(
                new AvailabilityResponse(available)
        );
    }

    // ==========================================
    // 4. USER LOGIN
    // ==========================================

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResponse response =
                authService.loginUser(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 5. REFRESH ACCESS TOKEN
    // ==========================================

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshAccessToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        LoginResponse response =
                authService.refreshAccessToken(
                        request.refreshToken()
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 6. USER LOGOUT
    // ==========================================

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logoutUser(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        authService.logoutUser(request.refreshToken());

        return ResponseEntity.ok(
                new ApiResponse(true, "Logout successful")
        );
    }

    // ==========================================
    // 7. CHANGE PASSWORD
    // ==========================================

    @PutMapping("/change-password/{username}")
    public ResponseEntity<ApiResponse> changePassword(
            @PathVariable String username,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        authService.changePassword(
                username,
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse(true, "Password changed successfully")
        );
    }

    // ==========================================
    // 8. REQUEST PASSWORD RESET
    // ==========================================

    @PostMapping("/password-reset/request")
    public ResponseEntity<PasswordResetResponse> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request
    ) {

        String resetToken =
                authService.requestPasswordReset(request.email());

        return ResponseEntity.ok(
                new PasswordResetResponse(
                        true,
                        "Password reset token generated",
                        resetToken
                )
        );
    }

    // ==========================================
    // 9. RESET PASSWORD
    // ==========================================

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse> resetPassword(
            @Valid @RequestBody ConfirmPasswordResetRequest request
    ) {

        authService.resetPassword(
                request.resetToken(),
                request.newPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse(true, "Password reset successfully")
        );
    }

    // ==========================================
    // 10. GET ACCOUNT DETAILS
    // ==========================================

    @GetMapping("/account/{username}")
    public ResponseEntity<AccountDetailsResponse> getAccountDetails(
            @PathVariable String username
    ) {

        AccountDetailsResponse response =
                authService.getAccountDetails(username);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 11. UPDATE ACCOUNT STATUS
    // ==========================================

    @PatchMapping("/account/{username}/status")
    public ResponseEntity<ApiResponse> updateAccountStatus(
            @PathVariable String username,
            @RequestParam AccountStatus status
    ) {

        authService.updateAccountStatus(username, status);

        return ResponseEntity.ok(
                new ApiResponse(true, "Account status updated")
        );
    }

    // ==========================================
    // 12. DEACTIVATE ACCOUNT
    // ==========================================

    @PatchMapping("/account/{username}/deactivate")
    public ResponseEntity<ApiResponse> deactivateAccount(
            @PathVariable String username
    ) {

        authService.deactivateAccount(username);

        return ResponseEntity.ok(
                new ApiResponse(true, "Account deactivated successfully")
        );
    }

    // ==========================================
    // 13. LOCK ACCOUNT
    // ==========================================

    @PatchMapping("/account/{username}/lock")
    public ResponseEntity<ApiResponse> lockAccount(
            @PathVariable String username
    ) {

        authService.lockAccount(username);

        return ResponseEntity.ok(
                new ApiResponse(true, "Account locked successfully")
        );
    }

    // ==========================================
    // 14. UNLOCK ACCOUNT
    // ==========================================

    @PatchMapping("/account/{username}/unlock")
    public ResponseEntity<ApiResponse> unlockAccount(
            @PathVariable String username
    ) {

        authService.unlockAccount(username);

        return ResponseEntity.ok(
                new ApiResponse(true, "Account unlocked successfully")
        );
    }

    // ==========================================
    // 15. CHECK ACCOUNT STATUS
    // ==========================================

    @GetMapping("/account/{username}/status")
    public ResponseEntity<AccountStatusResponse> checkAccountStatus(
            @PathVariable String username
    ) {

        AccountStatus status =
                authService.checkAccountStatus(username);

        return ResponseEntity.ok(
                new AccountStatusResponse(status)
        );
    }

    // ==========================================
    // RESPONSE DTOs
    // ==========================================

    public record AvailabilityResponse(
            boolean available
    ) {}

    public record ApiResponse(
            boolean success,
            String message
    ) {}

    public record AccountStatusResponse(
            AccountStatus status
    ) {}

    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token is required")
            String refreshToken
    ) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "Current password is required")
            String currentPassword,

            @NotBlank(message = "New password is required")
            @Size(min = 8, max = 100)
            String newPassword
    ) {}

    public record PasswordResetRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email address")
            String email
    ) {}

    public record ConfirmPasswordResetRequest(
            @NotBlank(message = "Reset token is required")
            String resetToken,

            @NotBlank(message = "New password is required")
            @Size(min = 8, max = 100)
            String newPassword
    ) {}

    public record PasswordResetResponse(
            boolean success,
            String message,
            String resetToken
    ) {}
}
