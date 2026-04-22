package com.duoclieu.chatbot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity lưu metadata của tài liệu PDF/DOCX đã được upload bởi user.
 * Nội dung file không lưu — chỉ lưu text đã được tạo embedding trong DocumentEmbedding.
 */
@Entity
@Table(name = "document_uploads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_type", nullable = false, length = 10)
    private String fileType; // "PDF" hoặc "DOCX"

    @Column(name = "file_size")
    private Long fileSize; // bytes

    @Column(name = "chunk_count")
    private Integer chunkCount; // số chunks đã tạo embedding

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "PROCESSING"; // PROCESSING | READY | FAILED

    @CreationTimestamp
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
