package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.DocumentUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentUploadRepository extends JpaRepository<DocumentUpload, Long> {

    /**
     * Lấy danh sách tài liệu chưa bị xóa của một user, mới nhất trước
     */
    @Query("SELECT d FROM DocumentUpload d WHERE d.user.id = :userId AND d.deletedAt IS NULL ORDER BY d.uploadedAt DESC")
    List<DocumentUpload> findActiveByUserId(@Param("userId") Long userId);

    /**
     * Tìm tài liệu theo id và userId (kiểm tra quyền sở hữu)
     */
    @Query("SELECT d FROM DocumentUpload d WHERE d.id = :id AND d.user.id = :userId AND d.deletedAt IS NULL")
    java.util.Optional<DocumentUpload> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
