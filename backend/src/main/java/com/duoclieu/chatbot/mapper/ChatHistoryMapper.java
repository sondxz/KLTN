package com.duoclieu.chatbot.mapper;

import com.duoclieu.chatbot.dto.response.ChatResponse;
import com.duoclieu.chatbot.dto.response.ConversationResponse;
import com.duoclieu.chatbot.entity.ChatHistory;
import com.duoclieu.chatbot.entity.Conversation;
import org.springframework.stereotype.Component;

@Component
public class ChatHistoryMapper {

    public ChatResponse toResponse(ChatHistory chatHistory) {
        return ChatResponse.builder()
                .conversationId(chatHistory.getConversation().getId())
                .role(chatHistory.getRole().name().toLowerCase())
                .message(chatHistory.getMessage())
                .createdAt(chatHistory.getCreatedAt())
                .build();
    }

    public ConversationResponse toConversationResponse(Conversation conversation) {
        return ConversationResponse.builder()
                .id(conversation.getId())
                .title(conversation.getTitle())
                .createdAt(conversation.getCreatedAt())
                .build();
    }
}
