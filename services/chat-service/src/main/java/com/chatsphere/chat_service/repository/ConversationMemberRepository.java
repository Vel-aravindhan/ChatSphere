package com.chatsphere.chat_service.repository;

import com.chatsphere.chat_service.entity.ConversationMember;
import com.chatsphere.chat_service.entity.MemberRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {

    Optional<ConversationMember> findByConversationIdAndUserId(Long conversationId, Long userId);

    List<ConversationMember> findByConversationIdAndActiveTrue(Long conversationId);

    List<ConversationMember> findByUserIdAndActiveTrue(Long userId);

    boolean existsByConversationIdAndUserIdAndActiveTrue(Long conversationId, Long userId);

    long countByConversationIdAndActiveTrue(Long conversationId);

    long countByConversationIdAndRoleAndActiveTrue(Long conversationId, MemberRole role);
}