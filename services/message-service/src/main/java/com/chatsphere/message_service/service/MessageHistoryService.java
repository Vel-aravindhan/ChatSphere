package com.chatsphere.message_service.service;

import com.chatsphere.message_service.client.ChatClient;
import com.chatsphere.message_service.dto.MessageResponse;
import com.chatsphere.message_service.mapper.MessageMapper;
import com.chatsphere.message_service.repository.MessageRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageHistoryService {

    private final MessageRepository messageRepository;
    private final ChatClient chatClient;
    private final MessageMapper messageMapper;

    public MessageHistoryService(
            MessageRepository messageRepository,
            ChatClient chatClient,
            MessageMapper messageMapper
    ) {
        this.messageRepository = messageRepository;
        this.chatClient = chatClient;
        this.messageMapper = messageMapper;
    }

    // Messages of a chat, newest first, one page at a time
    @Transactional(readOnly = true)
    public List<MessageResponse> getHistory(
            String authorization,
            Long chatId,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException("Page must be 0 or more");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!chatClient.isMember(chatId, authorization)) {
            throw new SecurityException("You are not a member of this chat");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        return messageRepository.findByChatId(chatId, pageable)
                .getContent()
                .stream()
                .map(messageMapper::toResponse)
                .toList();
    }
}