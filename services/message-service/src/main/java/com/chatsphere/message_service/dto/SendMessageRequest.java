package com.chatsphere.message_service.dto;

import com.chatsphere.message_service.entity.MessageType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SendMessageRequest {

    @NotNull(message = "Chat id is required")
    private Long chatId;

    @NotNull(message = "Message type is required")
    private MessageType type;

    @Size(max = 4000, message = "Message must be at most 4000 characters")
    private String content;

    // Required for IMAGE, AUDIO and FILE messages
    private Long fileId;
}