package com.duoclieu.chatbot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "herb_embeddings", indexes = {
        @Index(name = "idx_herb_embeddings_herb_id", columnList = "herb_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HerbEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "herb_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_herb_embedding_herb"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Herb herb;

    @Column(name = "chunk_text", columnDefinition = "TEXT", nullable = false)
    private String chunkText;

    // Cột embedding (vector(1024)) được quản lý qua native query, không map trong JPA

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
