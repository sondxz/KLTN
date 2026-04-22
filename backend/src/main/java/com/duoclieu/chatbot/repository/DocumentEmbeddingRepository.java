package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.DocumentEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentEmbeddingRepository extends JpaRepository<DocumentEmbedding, Long> {

    List<DocumentEmbedding> findByDocumentId(Long documentId);

    void deleteByDocumentId(Long documentId);

    /**
     * Lưu embedding dạng vector(1024) qua native query (pgvector)
     */
    @Modifying
    @Query(value = "INSERT INTO document_embeddings (document_id, chunk_text, embedding, model, chunk_index, created_at) " +
            "VALUES (:documentId, :chunkText, cast(:embedding as vector), :model, :chunkIndex, CURRENT_TIMESTAMP)",
            nativeQuery = true)
    void saveWithEmbedding(@Param("documentId") Long documentId,
                           @Param("chunkText") String chunkText,
                           @Param("embedding") String embedding,
                           @Param("model") String model,
                           @Param("chunkIndex") int chunkIndex);

    /**
     * Tìm top-k chunks gần nhất trong tài liệu đã upload (pgvector cosine similarity)
     */
    @Query(value = "SELECT de.id, de.document_id, de.chunk_text, " +
            "1 - (de.embedding <=> cast(:queryVector as vector)) as similarity " +
            "FROM document_embeddings de " +
            "JOIN document_uploads du ON de.document_id = du.id " +
            "WHERE de.embedding IS NOT NULL AND du.deleted_at IS NULL AND du.user_id = :userId " +
            "ORDER BY de.embedding <=> cast(:queryVector as vector) " +
            "LIMIT :topK", nativeQuery = true)
    List<Object[]> findTopKSimilarByUser(@Param("queryVector") String queryVector,
                                         @Param("userId") Long userId,
                                         @Param("topK") int topK);
}
