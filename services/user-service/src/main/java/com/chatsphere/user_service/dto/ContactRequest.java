package com.chatsphere.user_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContactRequest {

    @NotNull(message = "Contact user id is required")
    private Long contactUserId;

    @Size(max = 100, message = "Nickname must be at most 100 characters")
    private String nickname;
}