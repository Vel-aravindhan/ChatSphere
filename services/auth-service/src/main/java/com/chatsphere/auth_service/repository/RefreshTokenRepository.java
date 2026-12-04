package com.chatsphere.auth_service.repository;

import com.chatsphere.auth_service.entity.RefreshToken;
import com.chatsphere.auth_service.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByUser(User user);

}
