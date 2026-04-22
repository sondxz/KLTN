package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.constants.AppConstants;
import com.duoclieu.chatbot.constants.MessageConstants;
import com.duoclieu.chatbot.dto.request.ChatRequest;
import com.duoclieu.chatbot.dto.response.ChatResponse;
import com.duoclieu.chatbot.dto.response.ConversationResponse;
import com.duoclieu.chatbot.entity.ChatHistory;
import com.duoclieu.chatbot.entity.Conversation;
import com.duoclieu.chatbot.entity.Herb;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.enums.ChatRole;
import com.duoclieu.chatbot.exception.ResourceNotFoundException;
import com.duoclieu.chatbot.mapper.ChatHistoryMapper;
import com.duoclieu.chatbot.repository.ChatHistoryRepository;
import com.duoclieu.chatbot.repository.ConversationRepository;
import com.duoclieu.chatbot.repository.HerbRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service chính xử lý luồng chat RAG
 */
@Service
@SuppressWarnings("null")
public class ChatService {

        private static final Logger log = LoggerFactory.getLogger(ChatService.class);

        private final EmbeddingService embeddingService;
        private final VectorSearchService vectorSearchService;
        private final LLMService llmService;
        private final ChatHistoryRepository chatHistoryRepository;
        private final ConversationRepository conversationRepository;
        private final UserRepository userRepository;
        private final HerbRepository herbRepository;
        private final ChatHistoryMapper chatHistoryMapper;

        private static final Set<String> VN_STOP_WORDS = Set.of(
                        "la", "gi", "co", "cua", "cho", "ve", "toi", "ban", "minh", "cay", "duoc", "lieu",
                        "thuoc", "nao", "voi", "cac", "nhung", "trong", "khong", "the", "mot", "nhieu");

        public ChatService(EmbeddingService embeddingService,
                        VectorSearchService vectorSearchService,
                        LLMService llmService,
                        ChatHistoryRepository chatHistoryRepository,
                        ConversationRepository conversationRepository,
                        UserRepository userRepository,
                        HerbRepository herbRepository,
                        ChatHistoryMapper chatHistoryMapper) {
                this.embeddingService = embeddingService;
                this.vectorSearchService = vectorSearchService;
                this.llmService = llmService;
                this.chatHistoryRepository = chatHistoryRepository;
                this.conversationRepository = conversationRepository;
                this.userRepository = userRepository;
                this.herbRepository = herbRepository;
                this.chatHistoryMapper = chatHistoryMapper;
        }

        /**
         * Xử lý câu hỏi theo luồng RAG:
         * 1. Tạo embedding cho câu hỏi
         * 2. Tìm top-k chunks gần nhất
         * 3. Ghép context
         * 4. Gửi vào LLM
         * 5. Lưu lịch sử
         */
        @Transactional
        public ChatResponse processChat(ChatRequest request, String username) {
                log.info("Processing chat for user: {}", username);

                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

                // Tìm hoặc tạo conversation
                Conversation conversation;
                if (request.getConversationId() != null) {
                        conversation = conversationRepository
                                        .findByIdAndUserId(request.getConversationId(), user.getId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id",
                                                        request.getConversationId()));
                } else {
                        // Tạo conversation mới, lấy 50 ký tự đầu làm title
                        String title = request.getMessage().length() > 50
                                        ? request.getMessage().substring(0, 50) + "..."
                                        : request.getMessage();
                        conversation = Conversation.builder()
                                        .user(user)
                                        .title(title)
                                        .build();
                        conversation = conversationRepository.save(conversation);
                }

                String userMessage = request.getMessage();
                String botResponse;

                try {
                        // Step 1: Tạo embedding cho câu hỏi
                        float[] queryEmbedding = embeddingService.createEmbedding(userMessage);

                        String context = "";
                        if (queryEmbedding.length > 0) {
                                // Step 2: Tìm top-k vectors gần nhất
                                List<VectorSearchService.SearchResult> searchResults = vectorSearchService.searchTopK(
                                                queryEmbedding,
                                                AppConstants.TOP_K_RESULTS);

                                // Step 3: Ghép context kèm theo link nguồn
                                context = searchResults.stream()
                                                .map(res -> {
                                                    Herb herb = herbRepository.findById(res.herbId()).orElse(null);
                                                    String url = (herb != null) ? herb.getSourceUrl() : "";
                                                    return String.format("[Dữ liệu: %s | Nguồn tham khảo: %s]\n%s", 
                                                        (herb != null ? herb.getName() : ""), url, res.chunkText());
                                                })
                                                .collect(Collectors.joining("\n\n---\n\n"));

                                if (context.isBlank()) {
                                        log.warn("Vector search returned empty context, falling back to keyword search");
                                }
                        }

                        // Fallback: Tìm kiếm bằng keyword + matching theo tên dược liệu
                        if (context.isBlank()) {
                                List<Herb> herbs = findRelevantHerbs(userMessage);
                                context = herbs.stream()
                                                .limit(AppConstants.TOP_K_RESULTS)
                                                .map(Herb::toFullText)
                                                .collect(Collectors.joining("\n\n---\n\n"));
                        }

                        if (context.isBlank()) {
                                context = MessageConstants.NO_CONTEXT_FOUND;
                        }

                        // Step 4: Tạo prompt RAG và gửi vào LLM
                        String prompt = llmService.buildRAGPrompt(userMessage, context);
                        botResponse = llmService.generateResponse(prompt);

                } catch (Exception e) {
                        log.error("Error processing chat: {}", e.getMessage());
                        botResponse = MessageConstants.CHAT_ERROR;
                }

                // Step 5: Lưu lịch sử hội thoại — lưu cả user message và bot response
                ChatHistory userChat = ChatHistory.builder()
                                .conversation(conversation)
                                .role(ChatRole.USER)
                                .message(userMessage)
                                .build();
                chatHistoryRepository.save(userChat);

                ChatHistory botChat = ChatHistory.builder()
                                .conversation(conversation)
                                .role(ChatRole.ASSISTANT)
                                .message(botResponse)
                                .build();
                chatHistoryRepository.save(botChat);

                return ChatResponse.builder()
                                .conversationId(conversation.getId())
                                .role("assistant")
                                .message(userMessage)
                                .botResponse(botResponse)
                                .createdAt(botChat.getCreatedAt())
                                .build();
        }

        private List<Herb> findRelevantHerbs(String userMessage) {
                Map<Long, Herb> unique = new LinkedHashMap<>();

                // Pass 1: Search trực tiếp theo toàn bộ câu hỏi
                herbRepository.searchByKeyword(userMessage)
                                .forEach(herb -> unique.put(herb.getId(), herb));

                String normalizedMessage = normalize(userMessage);
                List<Herb> allHerbs = herbRepository.findAll();

                // Pass 2: Matching theo tên dược liệu xuất hiện trong câu hỏi
                for (Herb herb : allHerbs) {
                        String normalizedHerbName = normalize(herb.getName());
                        if (!normalizedHerbName.isBlank() && normalizedMessage.contains(normalizedHerbName)) {
                                unique.put(herb.getId(), herb);
                        }
                }

                // Pass 3: Search theo token quan trọng
                if (unique.isEmpty()) {
                        for (String token : normalizedMessage.split("\\s+")) {
                                if (token.length() < 3 || VN_STOP_WORDS.contains(token)) {
                                        continue;
                                }
                                herbRepository.searchByKeyword(token)
                                                .forEach(herb -> unique.put(herb.getId(), herb));
                        }
                }

                return unique.values().stream().collect(Collectors.toList());
        }

        private String normalize(String input) {
                if (input == null) {
                        return "";
                }
                String noDiacritics = Normalizer.normalize(input, Normalizer.Form.NFD)
                                .replaceAll("\\p{M}+", "");
                return noDiacritics
                                .toLowerCase(Locale.ROOT)
                                .replaceAll("[^a-z0-9\\s]", " ")
                                .replaceAll("\\s+", " ")
                                .trim();
        }

        /**
         * Lấy danh sách conversations của user
         */
        public List<ConversationResponse> getConversations(String username) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

                return conversationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                                .stream()
                                .map(chatHistoryMapper::toConversationResponse)
                                .collect(Collectors.toList());
        }

        /**
         * Lấy chat history theo conversation
         */
        public List<ChatResponse> getConversationMessages(String username, Long conversationId) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

                // Verify user owns this conversation
                conversationRepository.findByIdAndUserId(conversationId, user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

                return chatHistoryRepository
                                .findByConversationIdOrderByCreatedAtAsc(conversationId)
                                .stream()
                                .map(chatHistoryMapper::toResponse)
                                .collect(Collectors.toList());
        }

        /**
         * Xóa conversation
         */
        @Transactional
        public void deleteConversation(String username, Long conversationId) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

                Conversation conversation = conversationRepository.findByIdAndUserId(conversationId, user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

                // Xóa mềm: đặt deleted_at thay vì xóa vĩnh viễn
                LocalDateTime now = LocalDateTime.now();
                chatHistoryRepository.softDeleteByConversationId(conversationId, now);
                conversation.setDeletedAt(now);
                conversationRepository.save(conversation);
                log.info("Soft-deleted conversation {} for user {}", conversationId, username);
        }
}
