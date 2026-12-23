package com.chatsphere.message_service.service;

import com.chatsphere.message_service.client.ChatClient;
import com.chatsphere.message_service.dto.ReceiptResponse;
import com.chatsphere.message_service.entity.Message;
import com.chatsphere.message_service.entity.MessageReceipt;
import com.chatsphere.message_service.entity.ReceiptStatus;
import com.chatsphere.message_service.mapper.MessageMapper;
import com.chatsphere.message_service.repository.MessageReceiptRepository;
import com.chatsphere.message_service.repository.MessageRepository;
import com.chatsphere.message_service.websocket.LiveEventPublisher;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReceiptService {

    private final MessageRepository messageRepository;
    private final MessageReceiptRepository receiptRepository;
    private final ChatClient chatClient;
    private final MessageMapper messageMapper;
    private final LiveEventPublisher liveEventPublisher;

    public ReceiptService(
            MessageRepository messageRepository,
            MessageReceiptRepository receiptRepository,
            ChatClient chatClient,
            MessageMapper messageMapper,
            LiveEventPublisher liveEventPublisher
    ) {
        this.messageRepository = messageRepository;
        this.receiptRepository = receiptRepository;
        this.chatClient = chatClient;
        this.messageMapper = messageMapper;
        this.liveEventPublisher = liveEventPublisher;
    }

    // 1. My app received the message
    @Transactional
    public ReceiptResponse markDelivered(
            Long userId,
            String authorization,
            Long messageId
    ) {

        Message message = findAllowedMessage(userId, authorization, messageId);

        MessageReceipt receipt = findOrCreate(message, userId);

        // Never move a READ receipt back to DELIVERED
        if (receipt.getStatus() == null) {
            receipt.setStatus(ReceiptStatus.DELIVERED);
            receipt.setDeliveredAt(LocalDateTime.now());
        }

        ReceiptResponse response =
                messageMapper.toResponse(receiptRepository.save(receipt));

        liveEventPublisher.publish(
                message.getChatId(), "MESSAGE_DELIVERED", response
        );

        return response;
    }

    // 2. I opened and read the message
    @Transactional
    public ReceiptResponse markRead(
            Long userId,
            String authorization,
            Long messageId
    ) {

        Message message = findAllowedMessage(userId, authorization, messageId);

        MessageReceipt receipt = findOrCreate(message, userId);

        LocalDateTime now = LocalDateTime.now();

        if (receipt.getDeliveredAt() == null) {
            receipt.setDeliveredAt(now);
        }

        if (receipt.getStatus() != ReceiptStatus.READ) {
            receipt.setStatus(ReceiptStatus.READ);
            receipt.setReadAt(now);
        }

        ReceiptResponse response =
                messageMapper.toResponse(receiptRepository.save(receipt));

        liveEventPublisher.publish(
                message.getChatId(), "MESSAGE_READ", response
        );

        return response;
    }

    // 3. The sender sees who received and read the message
    @Transactional(readOnly = true)
    public List<ReceiptResponse> getReceipts(Long userId, Long messageId) {

        Message message = findMessage(messageId);

        if (!message.getSenderId().equals(userId)) {
            throw new SecurityException(
                    "Only the sender can see the receipts of a message"
            );
        }

        return receiptRepository.findByMessageId(messageId)
                .stream()
                .map(messageMapper::toResponse)
                .toList();
    }

    // The message must exist, I must be in its chat, and it must not be my own
    private Message findAllowedMessage(
            Long userId,
            String authorization,
            Long messageId
    ) {

        Message message = findMessage(messageId);

        if (message.getSenderId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You cannot send a receipt for your own message"
            );
        }

        if (!chatClient.isMember(message.getChatId(), authorization)) {
            throw new SecurityException("You are not a member of this chat");
        }

        return message;
    }

    private MessageReceipt findOrCreate(Message message, Long userId) {

        return receiptRepository
                .findByMessageIdAndUserId(message.getId(), userId)
                .orElseGet(() -> {
                    MessageReceipt receipt = new MessageReceipt();
                    receipt.setMessage(message);
                    receipt.setUserId(userId);
                    return receipt;
                });
    }

    private Message findMessage(Long messageId) {

        return messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message not found")
                );
    }
}