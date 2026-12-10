package com.chatsphere.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfilePictureRequest {

    @NotBlank(message = "Profile picture URL is required")
    @Size(max = 500, message = "Profile picture URL must be at most 500 characters")
    private String profilePictureUrl;
}