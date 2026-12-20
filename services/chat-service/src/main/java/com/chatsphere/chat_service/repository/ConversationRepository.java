package com.chatsphere.chat_service.repository;

import com.chatsphere.chat_service.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByPrivateKey(String privateKey);
}