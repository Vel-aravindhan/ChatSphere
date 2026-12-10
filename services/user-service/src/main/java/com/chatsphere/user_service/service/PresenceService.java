package com.chatsphere.user_service.service;

import com.chatsphere.user_service.dto.PresenceResponse;
import com.chatsphere.user_service.entity.UserPresence;
import com.chatsphere.user_service.repository.UserPresenceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PresenceService {

    private final UserPresenceRepository userPresenceRepository;

    public PresenceService(UserPresenceRepository userPresenceRepository) {
        this.userPresenceRepository = userPresenceRepository;
    }

    // 1. Mark a user as online
    @Transactional
    public PresenceResponse setOnline(Long authUserId) {

        UserPresence presence = findOrCreate(authUserId);

        presence.setOnline(true);
        presence.setLastSeen(LocalDateTime.now());

        return toResponse(userPresenceRepository.save(presence));
    }

    // 2. Mark a user as offline and record last seen
    @Transactional
    public PresenceResponse setOffline(Long authUserId) {

        UserPresence presence = findOrCreate(authUserId);

        presence.setOnline(false);
        presence.setLastSeen(LocalDateTime.now());

        return toResponse(userPresenceRepository.save(presence));
    }

    // 3. Get a user's presence (offline with no last seen if never recorded)
    @Transactional(readOnly = true)
    public PresenceResponse getPresence(Long authUserId) {

        return userPresenceRepository.findByAuthUserId(authUserId)
                .map(this::toResponse)
                .orElseGet(() -> new PresenceResponse(authUserId, false, null));
    }

    // Shared helper: find the presence row or start a new one
    private UserPresence findOrCreate(Long authUserId) {

        return userPresenceRepository.findByAuthUserId(authUserId)
                .orElseGet(() -> {
                    UserPresence presence = new UserPresence();
                    presence.setAuthUserId(authUserId);
                    return presence;
                });
    }

    // Shared helper: entity to response
    private PresenceResponse toResponse(UserPresence presence) {

        return new PresenceResponse(
                presence.getAuthUserId(),
                presence.isOnline(),
                presence.getLastSeen()
        );
    }
}