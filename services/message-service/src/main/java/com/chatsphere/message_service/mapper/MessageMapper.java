package com.chatsphere.message_service.mapper;

import com.chatsphere.message_service.dto.MessageResponse;
import com.chatsphere.message_service.dto.ReceiptResponse;
import com.chatsphere.message_service.entity.Message;
import com.chatsphere.message_service.entity.MessageReceipt;

import org.springframework.stereotype.Component;

@Component
public class MessageMapper {

    // A deleted message keeps its row, but its content and file are hidden
    public MessageResponse toResponse(Message message) {

        return new MessageResponse(
                message.getId(),
                message.getChatId(),
                message.getSenderId(),
                message.getType(),
                message.isDeleted() ? null : message.getContent(),
                message.isDeleted() ? null : message.getFileId(),
                message.isEdited(),
                message.isDeleted(),
                message.getCreatedAt(),
                message.getUpdatedAt()
        );
    }

    public ReceiptResponse toResponse(MessageReceipt receipt) {

        return new ReceiptResponse(
                receipt.getMessage().getId(),
                receipt.getUserId(),
                receipt.getStatus(),
                receipt.getDeliveredAt(),
                receipt.getReadAt()
        );
    }
}