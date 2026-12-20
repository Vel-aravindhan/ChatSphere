package com.chatsphere.chat_service.service;

import com.chatsphere.chat_service.dto.ChatResponse;
import com.chatsphere.chat_service.dto.GroupCreateRequest;
import com.chatsphere.chat_service.dto.GroupUpdateRequest;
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
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class GroupService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final ChatMapper chatMapper;

    public GroupService(
            ConversationRepository conversationRepository,
            ConversationMemberRepository memberRepository,
            ChatMapper chatMapper
    ) {
        this.conversationRepository = conversationRepository;
        this.memberRepository = memberRepository;
        this.chatMapper = chatMapper;
    }

    // 1. Create a group; the creator becomes its admin
    @Transactional
    public ChatResponse createGroup(Long creatorId, GroupCreateRequest request) {

        Conversation conversation = new Conversation();
        conversation.setType(ConversationType.GROUP);
        conversation.setName(request.getName().trim());
        conversation.setDescription(request.getDescription());
        conversation.setCreatedBy(creatorId);
        conversation = conversationRepository.save(conversation);

        addMember(conversation, creatorId, MemberRole.ADMIN);

        if (request.getMemberIds() != null) {

            Set<Long> memberIds = new LinkedHashSet<>(request.getMemberIds());
            memberIds.remove(null);
            memberIds.remove(creatorId);

            for (Long memberId : memberIds) {
                addMember(conversation, memberId, MemberRole.MEMBER);
            }
        }

        return chatMapper.toResponse(conversation);
    }

    // 2. Change the group name and description (admin only)
    @Transactional
    public ChatResponse updateGroup(
            Long userId,
            Long chatId,
            GroupUpdateRequest request
    ) {

        Conversation conversation = findGroup(chatId);
        requireAdmin(chatId, userId);

        conversation.setName(request.getName().trim());
        conversation.setDescription(request.getDescription());

        return chatMapper.toResponse(conversationRepository.save(conversation));
    }

    // 3. Delete a group for everyone (admin only)
    //    The group disappears from every member's list; history stays in the database
    @Transactional
    public void deleteGroup(Long userId, Long chatId) {

        findGroup(chatId);
        requireAdmin(chatId, userId);

        LocalDateTime now = LocalDateTime.now();

        for (ConversationMember member :
                memberRepository.findByConversationIdAndActiveTrue(chatId)) {

            member.setActive(false);
            member.setLeftAt(now);
            memberRepository.save(member);
        }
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

    private void addMember(Conversation conversation, Long userId, MemberRole role) {

        ConversationMember member = new ConversationMember();
        member.setConversation(conversation);
        member.setUserId(userId);
        member.setRole(role);
        memberRepository.save(member);
    }
}