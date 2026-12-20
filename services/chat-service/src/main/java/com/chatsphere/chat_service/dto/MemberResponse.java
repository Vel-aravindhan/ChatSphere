package com.chatsphere.chat_service.dto;

import com.chatsphere.chat_service.entity.MemberRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponse {

    private Long userId;
    private MemberRole role;
    private LocalDateTime joinedAt;
}