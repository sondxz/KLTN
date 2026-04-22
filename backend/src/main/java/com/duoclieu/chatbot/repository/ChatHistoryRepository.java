package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findByConversationIdOrderByCreatedAtAsc(Long conversationId);

    ChatHistory findTopByConversationIdOrderByCreatedAtDesc(Long conversationId);

    void deleteByConversationId(Long conversationId);

    /**
     * Xóa mềm tất cả tin nhắn theo conversation
     */
    @Modifying
    @Query("UPDATE ChatHistory ch SET ch.deletedAt = :now WHERE ch.conversation.id = :conversationId AND ch.deletedAt IS NULL")
    void softDeleteByConversationId(@Param("conversationId") Long conversationId,
                                    @Param("now") LocalDateTime now);
}
