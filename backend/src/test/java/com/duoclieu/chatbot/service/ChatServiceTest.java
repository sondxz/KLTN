package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.request.ChatRequest;
import com.duoclieu.chatbot.dto.response.ChatResponse;
import com.duoclieu.chatbot.dto.response.ConversationResponse;
import com.duoclieu.chatbot.entity.ChatHistory;
import com.duoclieu.chatbot.entity.Conversation;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.enums.ChatRole;
import com.duoclieu.chatbot.mapper.ChatHistoryMapper;
import com.duoclieu.chatbot.repository.ChatHistoryRepository;
import com.duoclieu.chatbot.repository.ConversationRepository;
import com.duoclieu.chatbot.repository.HerbRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatService Unit Tests")
@SuppressWarnings("null")
class ChatServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private VectorSearchService vectorSearchService;

    @Mock
    private LLMService llmService;

    @Mock
    private ChatHistoryRepository chatHistoryRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HerbRepository herbRepository;

    @Mock
    private ChatHistoryMapper chatHistoryMapper;

    @InjectMocks
    private ChatService chatService;

    private User sampleUser;
    private Conversation sampleConversation;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();

        sampleConversation = Conversation.builder()
                .id(1L)
                .user(sampleUser)
                .title("Nghệ vàng có công dụng gì?")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("processChat - Xử lý câu hỏi thành công với embedding")
    void processChat_ShouldProcessWithEmbedding() {
        ChatRequest request = new ChatRequest("Nghệ vàng có công dụng gì?", null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(conversationRepository.save(any(Conversation.class))).thenReturn(sampleConversation);
        when(embeddingService.createEmbedding(anyString())).thenReturn(new float[] { 0.1f, 0.2f, 0.3f });
        when(vectorSearchService.searchTopK(any(float[].class), eq(3)))
                .thenReturn(List.of(
                        new VectorSearchService.SearchResult(1L, 1L, "Nghệ vàng là cây dược liệu...", 0.9)));
        when(llmService.buildRAGPrompt(anyString(), anyString())).thenReturn("prompt");
        when(llmService.generateResponse("prompt")).thenReturn("Nghệ vàng có nhiều công dụng...");
        when(chatHistoryRepository.save(any(ChatHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatResponse result = chatService.processChat(request, "testuser");

        assertThat(result).isNotNull();
        assertThat(result.getBotResponse()).isEqualTo("Nghệ vàng có nhiều công dụng...");
        assertThat(result.getConversationId()).isEqualTo(1L);
        verify(chatHistoryRepository, times(2)).save(any(ChatHistory.class));
    }

    @Test
    @DisplayName("processChat - Tạo conversation mới khi không có conversationId")
    void processChat_ShouldCreateNewConversation() {
        ChatRequest request = new ChatRequest("Câu hỏi", null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(conversationRepository.save(any(Conversation.class))).thenReturn(sampleConversation);
        when(embeddingService.createEmbedding(anyString())).thenReturn(new float[] {});
        when(herbRepository.searchByKeyword(anyString())).thenReturn(List.of());
        when(llmService.buildRAGPrompt(anyString(), anyString())).thenReturn("prompt");
        when(llmService.generateResponse("prompt")).thenReturn("Trả lời");
        when(chatHistoryRepository.save(any(ChatHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        ChatResponse result = chatService.processChat(request, "testuser");

        assertThat(result).isNotNull();
        assertThat(result.getConversationId()).isNotNull();
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    @DisplayName("getConversations - Trả về danh sách conversations")
    void getConversations_ShouldReturnConversationList() {
        Conversation conv2 = Conversation.builder()
                .id(2L).user(sampleUser).title("Conv 2").createdAt(LocalDateTime.now()).build();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(conversationRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(sampleConversation, conv2));
        when(chatHistoryMapper.toConversationResponse(any(Conversation.class)))
                .thenAnswer(inv -> {
                    Conversation c = inv.getArgument(0);
                    return ConversationResponse.builder().id(c.getId()).title(c.getTitle()).build();
                });

        List<ConversationResponse> conversations = chatService.getConversations("testuser");

        assertThat(conversations).hasSize(2);
    }

    @Test
    @DisplayName("getConversationMessages - Trả về tin nhắn theo conversation")
    void getConversationMessages_ShouldReturnMessages() {
        ChatHistory userMsg = ChatHistory.builder()
                .id(1L).conversation(sampleConversation).role(ChatRole.USER)
                .message("Nghệ vàng có công dụng gì?").createdAt(LocalDateTime.now()).build();
        ChatHistory botMsg = ChatHistory.builder()
                .id(2L).conversation(sampleConversation).role(ChatRole.ASSISTANT)
                .message("Nghệ vàng có nhiều công dụng...").createdAt(LocalDateTime.now()).build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(conversationRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(sampleConversation));
        when(chatHistoryRepository.findByConversationIdOrderByCreatedAtAsc(1L))
                .thenReturn(List.of(userMsg, botMsg));
        when(chatHistoryMapper.toResponse(any(ChatHistory.class)))
                .thenAnswer(inv -> {
                    ChatHistory ch = inv.getArgument(0);
                    return ChatResponse.builder()
                            .conversationId(ch.getConversation().getId())
                            .role(ch.getRole().name().toLowerCase()).message(ch.getMessage()).build();
                });

        List<ChatResponse> messages = chatService.getConversationMessages("testuser", 1L);

        assertThat(messages).hasSize(2);
        assertThat(messages.get(0).getRole()).isEqualTo("user");
        assertThat(messages.get(1).getRole()).isEqualTo("assistant");
    }
}
