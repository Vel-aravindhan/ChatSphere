package com.chatsphere.message_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EditMessageRequest {

    @NotBlank(message = "Message content is required")
    @Size(max = 4000, message = "Message must be at most 4000 characters")
    private String content;
}