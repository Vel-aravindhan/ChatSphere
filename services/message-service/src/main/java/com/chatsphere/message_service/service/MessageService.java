package com.chatsphere.message_service.service;

import com.chatsphere.message_service.client.ChatClient;
import com.chatsphere.message_service.dto.MessageResponse;
import com.chatsphere.message_service.dto.SendMessageRequest;
import com.chatsphere.message_service.entity.Message;
import com.chatsphere.message_service.entity.MessageType;
import com.chatsphere.message_service.mapper.MessageMapper;
import com.chatsphere.message_service.repository.MessageRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatClient chatClient;
    private final MessageMapper messageMapper;

    public MessageService(
            MessageRepository messageRepository,
            ChatClient chatClient,
            MessageMapper messageMapper
    ) {
        this.messageRepository = messageRepository;
        this.chatClient = chatClient;
        this.messageMapper = messageMapper;
    }

    // 1. Send a message to a chat I belong to
    @Transactional
    public MessageResponse sendMessage(
            Long senderId,
            String authorization,
            SendMessageRequest request
    ) {

        if (!chatClient.isMember(request.getChatId(), authorization)) {
            throw new SecurityException("You are not a member of this chat");
        }

        Message message = new Message();
        message.setChatId(request.getChatId());
        message.setSenderId(senderId);
        message.setType(request.getType());

        if (request.getType() == MessageType.TEXT) {

            if (request.getContent() == null || request.getContent().isBlank()) {
                throw new IllegalArgumentException(
                        "Text message content is required"
                );
            }

            message.setContent(request.getContent().trim());

        } else {

            if (request.getFileId() == null) {
                throw new IllegalArgumentException(
                        "File id is required for this message type"
                );
            }

            message.setFileId(request.getFileId());

            if (request.getContent() != null && !request.getContent().isBlank()) {
                message.setContent(request.getContent().trim());
            }
        }

        return messageMapper.toResponse(messageRepository.save(message));
    }

    // 2. Edit my own text message
    @Transactional
    public MessageResponse editMessage(
            Long userId,
            Long messageId,
            String newContent
    ) {

        Message message = findMessage(messageId);

        if (!message.getSenderId().equals(userId)) {
            throw new SecurityException("You can only edit your own messages");
        }

        if (message.isDeleted()) {
            throw new IllegalStateException("Message was deleted");
        }

        if (message.getType() != MessageType.TEXT) {
            throw new IllegalArgumentException(
                    "Only text messages can be edited"
            );
        }

        message.setContent(newContent.trim());
        message.setEdited(true);

        return messageMapper.toResponse(messageRepository.save(message));
    }

    // 3. Delete my own message (the row stays, its content is hidden)
    @Transactional
    public MessageResponse deleteMessage(Long userId, Long messageId) {

        Message message = findMessage(messageId);

        if (!message.getSenderId().equals(userId)) {
            throw new SecurityException("You can only delete your own messages");
        }

        if (message.isDeleted()) {
            throw new IllegalStateException("Message is already deleted");
        }

        message.setDeleted(true);
        message.setContent(null);

        return messageMapper.toResponse(messageRepository.save(message));
    }

    private Message findMessage(Long messageId) {

        return messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message not found")
                );
    }
}