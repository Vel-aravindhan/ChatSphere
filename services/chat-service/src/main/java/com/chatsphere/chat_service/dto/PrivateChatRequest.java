package com.chatsphere.chat_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PrivateChatRequest {

    @NotNull(message = "User id is required")
    private Long userId;
}