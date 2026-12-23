package com.chatsphere.message_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TypingEvent {

    private Long chatId;
    private Long userId;
    private boolean typing;

    public TypingEvent(Long chatId, Long userId, boolean typing) {
        this.chatId = chatId;
        this.userId = userId;
        this.typing = typing;
    }
}