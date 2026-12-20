package com.chatsphere.chat_service.dto;

import com.chatsphere.chat_service.entity.ConversationType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ChatResponse {

    private Long id;
    private ConversationType type;
    private String name;
    private String description;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MemberResponse> members;

    public ChatResponse(
            Long id,
            ConversationType type,
            String name,
            String description,
            Long createdBy,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            List<MemberResponse> members
    ) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.members = members;
    }
}