package com.duoclieu.chatbot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "herbs", indexes = {
        @Index(name = "idx_herbs_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Herb {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "scientific_name", length = 200)
    private String scientificName;

    @Column(length = 100)
    private String family;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String usages;

    @Column(columnDefinition = "TEXT")
    private String indication;

    @Column(columnDefinition = "TEXT")
    private String contraindication;

    @Column(length = 100)
    private String genus;

    @Column(name = "parts_used", columnDefinition = "TEXT")
    private String partsUsed;

    @Column(columnDefinition = "TEXT")
    private String distribution;

    @Column(columnDefinition = "TEXT")
    private String preparation;

    @Column(name = "side_effects", columnDefinition = "TEXT")
    private String sideEffects;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Tạo text đầy đủ dùng cho embedding
     */
    public String toFullText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tên: ").append(name).append("\n");
        if (scientificName != null) sb.append("Tên khoa học: ").append(scientificName).append("\n");
        if (genus != null) sb.append("Chi: ").append(genus).append("\n");
        if (family != null) sb.append("Họ: ").append(family).append("\n");
        if (description != null) sb.append("Mô tả: ").append(description).append("\n");
        if (usages != null) sb.append("Công dụng: ").append(usages).append("\n");
        if (indication != null) sb.append("Chỉ định: ").append(indication).append("\n");
        if (contraindication != null) sb.append("Chống chỉ định: ").append(contraindication).append("\n");
        if (partsUsed != null) sb.append("Bộ phận dùng: ").append(partsUsed).append("\n");
        if (distribution != null) sb.append("Vùng phân bố: ").append(distribution).append("\n");
        if (preparation != null) sb.append("Cách dùng: ").append(preparation).append("\n");
        if (sideEffects != null) sb.append("Tác dụng phụ: ").append(sideEffects).append("\n");
        if (sourceUrl != null) sb.append("Nguồn tham khảo: ").append(sourceUrl).append("\n");
        return sb.toString();
    }
}
