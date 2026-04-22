package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.constants.MessageConstants;
import com.duoclieu.chatbot.constants.RoleConstants;
import com.duoclieu.chatbot.dto.request.HerbRequest;
import com.duoclieu.chatbot.dto.response.ApiResponse;
import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.service.HerbService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/herbs")
@Tag(name = "Herbs (Admin)", description = "APIs quản lý dược liệu dành cho Admin")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize(RoleConstants.HAS_ROLE_ADMIN)
public class AdminHerbController {

    private final HerbService herbService;

    public AdminHerbController(HerbService herbService) {
        this.herbService = herbService;
    }

    @PostMapping
    @Operation(summary = "Thêm dược liệu", description = "Thêm dược liệu mới vào hệ thống")
    public ResponseEntity<ApiResponse<HerbResponse>> createHerb(@Valid @RequestBody HerbRequest request) {
        HerbResponse herb = herbService.createHerb(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(MessageConstants.HERB_CREATED, herb));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật dược liệu", description = "Cập nhật thông tin dược liệu")
    public ResponseEntity<ApiResponse<HerbResponse>> updateHerb(
            @PathVariable Long id,
            @Valid @RequestBody HerbRequest request) {
        HerbResponse herb = herbService.updateHerb(id, request);
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.HERB_UPDATED, herb));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa dược liệu", description = "Xóa dược liệu khỏi hệ thống")
    public ResponseEntity<ApiResponse<Void>> deleteHerb(@PathVariable Long id) {
        herbService.deleteHerb(id);
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.HERB_DELETED, null));
    }

    @PostMapping("/re-embed")
    @Operation(summary = "Tạo lại embeddings", description = "Tạo lại tất cả embeddings cho toàn bộ dược liệu (dùng khi đổi model embedding)")
    public ResponseEntity<ApiResponse<String>> reEmbedAll() {
        int count = herbService.reEmbedAllHerbs();
        return ResponseEntity.ok(ApiResponse.success("Đã tạo lại embedding cho " + count + " dược liệu thành công.", null));
    }
}
