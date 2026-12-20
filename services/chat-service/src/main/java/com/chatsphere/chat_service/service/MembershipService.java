package com.chatsphere.chat_service.service;

import com.chatsphere.chat_service.dto.ChatResponse;
import com.chatsphere.chat_service.entity.Conversation;
import com.chatsphere.chat_service.entity.ConversationMember;
import com.chatsphere.chat_service.entity.ConversationType;
import com.chatsphere.chat_service.entity.MemberRole;
import com.chatsphere.chat_service.mapper.ChatMapper;
import com.chatsphere.chat_service.repository.ConversationMemberRepository;
import com.chatsphere.chat_service.repository.ConversationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

@Service
public class MembershipService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final ChatMapper chatMapper;

    public MembershipService(
            ConversationRepository conversationRepository,
            ConversationMemberRepository memberRepository,
            ChatMapper chatMapper
    ) {
        this.conversationRepository = conversationRepository;
        this.memberRepository = memberRepository;
        this.chatMapper = chatMapper;
    }

    // 1. Add a member (admin only). A member who left can be added again.
    @Transactional
    public ChatResponse addMember(Long adminId, Long chatId, Long newUserId) {

        Conversation conversation = findGroup(chatId);
        requireAdmin(chatId, adminId);

        Optional<ConversationMember> existing =
                memberRepository.findByConversationIdAndUserId(chatId, newUserId);

        if (existing.isPresent()) {

            ConversationMember member = existing.get();

            if (member.isActive()) {
                throw new IllegalStateException("User is already a member");
            }

            member.setActive(true);
            member.setRole(MemberRole.MEMBER);
            member.setJoinedAt(LocalDateTime.now());
            member.setLeftAt(null);
            memberRepository.save(member);

        } else {

            ConversationMember member = new ConversationMember();
            member.setConversation(conversation);
            member.setUserId(newUserId);
            member.setRole(MemberRole.MEMBER);
            memberRepository.save(member);
        }

        return chatMapper.toResponse(conversation);
    }

    // 2. Remove a member (admin only)
    @Transactional
    public ChatResponse removeMember(Long adminId, Long chatId, Long targetUserId) {

        Conversation conversation = findGroup(chatId);
        requireAdmin(chatId, adminId);

        if (adminId.equals(targetUserId)) {
            throw new IllegalArgumentException(
                    "You cannot remove yourself, use leave instead"
            );
        }

        ConversationMember target = activeMember(chatId, targetUserId);

        target.setActive(false);
        target.setLeftAt(LocalDateTime.now());
        memberRepository.save(target);

        return chatMapper.toResponse(conversation);
    }

    // 3. Leave a group. If the last admin leaves, the longest-standing member becomes admin.
    @Transactional
    public void leaveGroup(Long userId, Long chatId) {

        findGroup(chatId);

        ConversationMember me = activeMember(chatId, userId);

        me.setActive(false);
        me.setLeftAt(LocalDateTime.now());
        memberRepository.save(me);

        boolean wasAdmin = me.getRole() == MemberRole.ADMIN;

        if (wasAdmin && memberRepository
                .countByConversationIdAndRoleAndActiveTrue(chatId, MemberRole.ADMIN) == 0) {

            memberRepository.findByConversationIdAndActiveTrue(chatId)
                    .stream()
                    .min(Comparator.comparing(ConversationMember::getJoinedAt))
                    .ifPresent(next -> {
                        next.setRole(MemberRole.ADMIN);
                        memberRepository.save(next);
                    });
        }
    }

    // 4. Make a member an admin (admin only)
    @Transactional
    public ChatResponse makeAdmin(Long adminId, Long chatId, Long targetUserId) {

        Conversation conversation = findGroup(chatId);
        requireAdmin(chatId, adminId);

        ConversationMember target = activeMember(chatId, targetUserId);

        if (target.getRole() == MemberRole.ADMIN) {
            throw new IllegalStateException("User is already an admin");
        }

        target.setRole(MemberRole.ADMIN);
        memberRepository.save(target);

        return chatMapper.toResponse(conversation);
    }

    // 5. Remove admin rights (admin only). A group must keep at least one admin.
    @Transactional
    public ChatResponse removeAdmin(Long adminId, Long chatId, Long targetUserId) {

        Conversation conversation = findGroup(chatId);
        requireAdmin(chatId, adminId);

        ConversationMember target = activeMember(chatId, targetUserId);

        if (target.getRole() != MemberRole.ADMIN) {
            throw new IllegalStateException("User is not an admin");
        }

        if (memberRepository.countByConversationIdAndRoleAndActiveTrue(
                chatId, MemberRole.ADMIN) <= 1) {
            throw new IllegalStateException(
                    "A group must have at least one admin"
            );
        }

        target.setRole(MemberRole.MEMBER);
        memberRepository.save(target);

        return chatMapper.toResponse(conversation);
    }

    // Helper: find a chat and make sure it is a group
    private Conversation findGroup(Long chatId) {

        Conversation conversation = conversationRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));

        if (conversation.getType() != ConversationType.GROUP) {
            throw new IllegalArgumentException(
                    "This action is only for group chats"
            );
        }

        return conversation;
    }

    // Helper: the user must be an active admin of this chat
    private void requireAdmin(Long chatId, Long userId) {

        ConversationMember member = memberRepository
                .findByConversationIdAndUserId(chatId, userId)
                .filter(ConversationMember::isActive)
                .orElseThrow(() ->
                        new SecurityException("You are not a member of this group")
                );

        if (member.getRole() != MemberRole.ADMIN) {
            throw new SecurityException("Only group admins can do this");
        }
    }

    // Helper: an active member of this chat, or "Member not found"
    private ConversationMember activeMember(Long chatId, Long userId) {

        return memberRepository
                .findByConversationIdAndUserId(chatId, userId)
                .filter(ConversationMember::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
    }
}