package com.duoclieu.chatbot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatResponse {
    private Long id;
    private Long conversationId;
    private String role;
    private String message;
    private String botResponse;
    private LocalDateTime createdAt;
}
