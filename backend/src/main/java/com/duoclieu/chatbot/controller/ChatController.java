package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.constants.MessageConstants;
import com.duoclieu.chatbot.dto.request.ChatRequest;
import com.duoclieu.chatbot.dto.response.ApiResponse;
import com.duoclieu.chatbot.dto.response.ChatResponse;
import com.duoclieu.chatbot.dto.response.ConversationResponse;
import com.duoclieu.chatbot.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "APIs chatbot hỏi đáp dược liệu")
@SecurityRequirement(name = "bearerAuth")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @Operation(summary = "Gửi câu hỏi", description = "Gửi câu hỏi về dược liệu cho chatbot")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        ChatResponse response = chatService.processChat(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/conversations")
    @Operation(summary = "Danh sách hội thoại", description = "Lấy danh sách các cuộc hội thoại")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getConversations(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<ConversationResponse> conversations = chatService.getConversations(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }

    @GetMapping("/conversations/{conversationId}")
    @Operation(summary = "Chi tiết hội thoại", description = "Lấy tin nhắn trong cuộc hội thoại")
    public ResponseEntity<ApiResponse<List<ChatResponse>>> getConversationMessages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<ChatResponse> messages = chatService.getConversationMessages(userDetails.getUsername(), conversationId);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "Xóa hội thoại", description = "Xóa một cuộc hội thoại")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        chatService.deleteConversation(userDetails.getUsername(), conversationId);
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.CONVERSATION_DELETED, null));
    }
}
