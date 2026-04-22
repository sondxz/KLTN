package com.duoclieu.chatbot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

/**
 * Entity lưu vector embedding của từng chunk text từ tài liệu PDF/DOCX.
 * Cột embedding (vector(1024)) được quản lý qua native query (pgvector).
 */
@Entity
@Table(name = "document_embeddings", indexes = {
        @Index(name = "idx_doc_embeddings_doc_id", columnList = "document_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_doc_embedding_document"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private DocumentUpload document;

    @Column(name = "chunk_text", columnDefinition = "TEXT", nullable = false)
    private String chunkText;

    // Cột embedding (vector(1024)) được quản lý qua native query
    @Column(length = 50)
    private String model;

    @Column(name = "chunk_index")
    @Builder.Default
    private Integer chunkIndex = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
