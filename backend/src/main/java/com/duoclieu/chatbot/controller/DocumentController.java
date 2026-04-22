package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.dto.response.ApiResponse;
import com.duoclieu.chatbot.dto.response.DocumentUploadResponse;
import com.duoclieu.chatbot.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@Tag(name = "Documents", description = "APIs upload và quản lý tài liệu PDF/DOCX")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload tài liệu", description = "Upload file PDF hoặc DOCX (tối đa 10MB). Hệ thống sẽ trích xuất nội dung và tạo embedding để chatbot sử dụng.")
    public ResponseEntity<ApiResponse<DocumentUploadResponse>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {
        DocumentUploadResponse response = documentService.uploadDocument(file, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Tài liệu đã được tải lên và xử lý thành công.", response));
    }

    @GetMapping
    @Operation(summary = "Danh sách tài liệu", description = "Lấy danh sách tài liệu đã upload của người dùng")
    public ResponseEntity<ApiResponse<List<DocumentUploadResponse>>> getDocuments(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<DocumentUploadResponse> documents = documentService.getDocuments(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa tài liệu", description = "Xóa tài liệu (xóa mềm) và các embedding liên quan")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        documentService.deleteDocument(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Tài liệu đã được xóa.", null));
    }
}
