package com.chatsphere.user_service.repository;

import com.chatsphere.user_service.entity.UserPresence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserPresenceRepository extends JpaRepository<UserPresence, Long> {

    Optional<UserPresence> findByAuthUserId(Long authUserId);
}