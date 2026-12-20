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

import java.util.Comparator;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final ChatMapper chatMapper;

    public ConversationService(
            ConversationRepository conversationRepository,
            ConversationMemberRepository memberRepository,
            ChatMapper chatMapper
    ) {
        this.conversationRepository = conversationRepository;
        this.memberRepository = memberRepository;
        this.chatMapper = chatMapper;
    }

    // 1. Create a private chat with another user, or return the existing one
    @Transactional
    public ChatResponse createOrGetPrivateChat(Long userId, Long otherUserId) {

        if (userId.equals(otherUserId)) {
            throw new IllegalArgumentException(
                    "You cannot start a chat with yourself"
            );
        }

        String key = Math.min(userId, otherUserId) + "_" + Math.max(userId, otherUserId);

        Conversation conversation = conversationRepository
                .findByPrivateKey(key)
                .orElseGet(() -> createPrivateChat(userId, otherUserId, key));

        return chatMapper.toResponse(conversation);
    }

    // 2. List all chats that I am an active member of, newest activity first
    @Transactional(readOnly = true)
    public List<ChatResponse> getMyChats(Long userId) {

        return memberRepository.findByUserIdAndActiveTrue(userId)
                .stream()
                .map(ConversationMember::getConversation)
                .sorted(Comparator.comparing(Conversation::getUpdatedAt).reversed())
                .map(chatMapper::toResponse)
                .toList();
    }

    // 3. Get one chat (only members may see it)
    @Transactional(readOnly = true)
    public ChatResponse getChat(Long userId, Long chatId) {

        Conversation conversation = conversationRepository.findById(chatId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chat not found")
                );

        if (!memberRepository.existsByConversationIdAndUserIdAndActiveTrue(chatId, userId)) {
            throw new SecurityException("You are not a member of this chat");
        }

        return chatMapper.toResponse(conversation);
    }

    // 4. Is this user an active member of this chat? (Message Service will ask this)
    @Transactional(readOnly = true)
    public boolean isMember(Long chatId, Long userId) {
        return memberRepository
                .existsByConversationIdAndUserIdAndActiveTrue(chatId, userId);
    }

    // Helper: build a new private chat with its two members
    private Conversation createPrivateChat(Long userId, Long otherUserId, String key) {

        Conversation conversation = new Conversation();
        conversation.setType(ConversationType.PRIVATE);
        conversation.setCreatedBy(userId);
        conversation.setPrivateKey(key);
        conversation = conversationRepository.save(conversation);

        addMember(conversation, userId, MemberRole.MEMBER);
        addMember(conversation, otherUserId, MemberRole.MEMBER);

        return conversation;
    }

    private void addMember(Conversation conversation, Long userId, MemberRole role) {

        ConversationMember member = new ConversationMember();
        member.setConversation(conversation);
        member.setUserId(userId);
        member.setRole(role);
        memberRepository.save(member);
    }
}