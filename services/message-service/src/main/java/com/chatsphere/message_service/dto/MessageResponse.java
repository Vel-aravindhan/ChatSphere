package com.chatsphere.message_service.dto;

import com.chatsphere.message_service.entity.MessageType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class MessageResponse {

    private Long id;
    private Long chatId;
    private Long senderId;
    private MessageType type;
    private String content;
    private Long fileId;
    private boolean edited;
    private boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MessageResponse(
            Long id,
            Long chatId,
            Long senderId,
            MessageType type,
            String content,
            Long fileId,
            boolean edited,
            boolean deleted,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.chatId = chatId;
        this.senderId = senderId;
        this.type = type;
        this.content = content;
        this.fileId = fileId;
        this.edited = edited;
        this.deleted = deleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}