package com.chatsphere.chat_service.mapper;

import com.chatsphere.chat_service.dto.ChatResponse;
import com.chatsphere.chat_service.dto.MemberResponse;
import com.chatsphere.chat_service.entity.Conversation;
import com.chatsphere.chat_service.entity.ConversationMember;
import com.chatsphere.chat_service.repository.ConversationMemberRepository;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatMapper {

    private final ConversationMemberRepository memberRepository;

    public ChatMapper(ConversationMemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public ChatResponse toResponse(Conversation conversation) {

        List<MemberResponse> members = memberRepository
                .findByConversationIdAndActiveTrue(conversation.getId())
                .stream()
                .map(this::toMemberResponse)
                .toList();

        return new ChatResponse(
                conversation.getId(),
                conversation.getType(),
                conversation.getName(),
                conversation.getDescription(),
                conversation.getCreatedBy(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                members
        );
    }

    private MemberResponse toMemberResponse(ConversationMember member) {
        return new MemberResponse(
                member.getUserId(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}