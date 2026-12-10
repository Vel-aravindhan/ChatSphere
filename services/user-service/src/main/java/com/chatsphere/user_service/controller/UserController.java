package com.chatsphere.user_service.controller;

import com.chatsphere.user_service.dto.PresenceResponse;
import com.chatsphere.user_service.dto.ProfilePictureRequest;
import com.chatsphere.user_service.dto.ProfileRequest;
import com.chatsphere.user_service.dto.ProfileResponse;
import com.chatsphere.user_service.service.PresenceService;
import com.chatsphere.user_service.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserProfileService userProfileService;
    private final PresenceService presenceService;

    public UserController(
            UserProfileService userProfileService,
            PresenceService presenceService
    ) {
        this.userProfileService = userProfileService;
        this.presenceService = presenceService;
    }

    // Create my profile
    @PostMapping("/profile")
    public ResponseEntity<ProfileResponse> createProfile(
            @RequestAttribute("authUserId") Long authUserId,
            @RequestAttribute("authUsername") String username,
            @Valid @RequestBody ProfileRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userProfileService.createProfile(authUserId, username, request));
    }

    // Get my profile
    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getMyProfile(
            @RequestAttribute("authUserId") Long authUserId
    ) {
        return ResponseEntity.ok(userProfileService.getMyProfile(authUserId));
    }

    // Update my display name and about
    @PutMapping("/profile")
    public ResponseEntity<ProfileResponse> updateProfile(
            @RequestAttribute("authUserId") Long authUserId,
            @Valid @RequestBody ProfileRequest request
    ) {
        return ResponseEntity.ok(userProfileService.updateProfile(authUserId, request));
    }

    // Update my profile picture link
    @PutMapping("/profile/picture")
    public ResponseEntity<ProfileResponse> updateProfilePicture(
            @RequestAttribute("authUserId") Long authUserId,
            @Valid @RequestBody ProfilePictureRequest request
    ) {
        return ResponseEntity.ok(
                userProfileService.updateProfilePicture(
                        authUserId,
                        request.getProfilePictureUrl()
                )
        );
    }

    // Search users by username or display name
    @GetMapping("/search")
    public ResponseEntity<List<ProfileResponse>> searchUsers(
            @RequestParam("query") String query
    ) {
        return ResponseEntity.ok(userProfileService.searchUsers(query));
    }

    // Get any user's profile by Auth user id
    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponse> getProfileByUserId(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(userProfileService.getProfileByUserId(userId));
    }

    // Mark myself online
    @PutMapping("/presence/online")
    public ResponseEntity<PresenceResponse> setOnline(
            @RequestAttribute("authUserId") Long authUserId
    ) {
        return ResponseEntity.ok(presenceService.setOnline(authUserId));
    }

    // Mark myself offline
    @PutMapping("/presence/offline")
    public ResponseEntity<PresenceResponse> setOffline(
            @RequestAttribute("authUserId") Long authUserId
    ) {
        return ResponseEntity.ok(presenceService.setOffline(authUserId));
    }

    // Get another user's presence
    @GetMapping("/{userId}/presence")
    public ResponseEntity<PresenceResponse> getPresence(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(presenceService.getPresence(userId));
    }
}