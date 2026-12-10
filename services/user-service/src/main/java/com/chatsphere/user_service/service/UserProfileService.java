package com.chatsphere.user_service.service;

import com.chatsphere.user_service.dto.ProfileRequest;
import com.chatsphere.user_service.dto.ProfileResponse;
import com.chatsphere.user_service.entity.UserProfile;
import com.chatsphere.user_service.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    // 1. Create the profile for a newly registered user
    @Transactional
    public ProfileResponse createProfile(
            Long authUserId,
            String username,
            ProfileRequest request
    ) {

        if (userProfileRepository.existsByAuthUserId(authUserId)) {
            throw new IllegalStateException("Profile already exists");
        }

        if (userProfileRepository.findByUsername(username).isPresent()) {
            throw new IllegalStateException("Username already has a profile");
        }

        UserProfile profile = new UserProfile();
        profile.setAuthUserId(authUserId);
        profile.setUsername(username);
        profile.setDisplayName(request.getDisplayName());
        profile.setAbout(request.getAbout());

        return toResponse(userProfileRepository.save(profile));
    }

    // 2. Get my own profile
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(Long authUserId) {
        return toResponse(findByAuthUserId(authUserId));
    }

    // 3. Get any user's profile by their Auth user id
    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long authUserId) {
        return toResponse(findByAuthUserId(authUserId));
    }

    // 4. Update display name and about
    @Transactional
    public ProfileResponse updateProfile(
            Long authUserId,
            ProfileRequest request
    ) {

        UserProfile profile = findByAuthUserId(authUserId);

        profile.setDisplayName(request.getDisplayName());
        profile.setAbout(request.getAbout());

        return toResponse(userProfileRepository.save(profile));
    }

    // 5. Update profile picture link
    @Transactional
    public ProfileResponse updateProfilePicture(
            Long authUserId,
            String profilePictureUrl
    ) {

        UserProfile profile = findByAuthUserId(authUserId);

        profile.setProfilePictureUrl(profilePictureUrl);

        return toResponse(userProfileRepository.save(profile));
    }

    // 6. Search users by username or display name
    @Transactional(readOnly = true)
    public List<ProfileResponse> searchUsers(String query) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search text is required");
        }

        return userProfileRepository
                .findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(
                        query.trim(),
                        query.trim()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Shared helper: find a profile or fail
    private UserProfile findByAuthUserId(Long authUserId) {

        return userProfileRepository.findByAuthUserId(authUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Profile not found")
                );
    }

    // Shared helper: entity to response
    private ProfileResponse toResponse(UserProfile profile) {

        return new ProfileResponse(
                profile.getId(),
                profile.getAuthUserId(),
                profile.getUsername(),
                profile.getDisplayName(),
                profile.getAbout(),
                profile.getProfilePictureUrl(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}