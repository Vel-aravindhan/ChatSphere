package com.chatsphere.message_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TypingRequest {

    private Long chatId;
    private boolean typing;
}