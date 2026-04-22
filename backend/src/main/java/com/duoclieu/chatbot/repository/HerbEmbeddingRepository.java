package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.HerbEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HerbEmbeddingRepository extends JpaRepository<HerbEmbedding, Long> {

    List<HerbEmbedding> findByHerbId(Long herbId);

    void deleteByHerbId(Long herbId);

    /**
     * Lưu embedding dạng vector(1024) qua native query (pgvector)
     */
    @Modifying
    @Query(value = "INSERT INTO herb_embeddings (herb_id, chunk_text, embedding, model, chunk_index, created_at) " +
            "VALUES (:herbId, :chunkText, cast(:embedding as vector), :model, :chunkIndex, CURRENT_TIMESTAMP)",
            nativeQuery = true)
    void saveWithEmbedding(@Param("herbId") Long herbId,
                           @Param("chunkText") String chunkText,
                           @Param("embedding") String embedding,
                           @Param("model") String model,
                           @Param("chunkIndex") int chunkIndex);

    /**
     * Tìm top-k chunks gần nhất bằng cosine similarity (pgvector)
     */
    @Query(value = "SELECT he.id, he.herb_id, he.chunk_text, " +
            "1 - (he.embedding <=> cast(:queryVector as vector)) as similarity " +
            "FROM herb_embeddings he WHERE he.embedding IS NOT NULL " +
            "ORDER BY he.embedding <=> cast(:queryVector as vector) " +
            "LIMIT :topK", nativeQuery = true)
    List<Object[]> findTopKSimilar(@Param("queryVector") String queryVector,
                                   @Param("topK") int topK);
}
