package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.dto.response.ApiResponse;
import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.service.HerbService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/herbs")
@Tag(name = "Herbs (Public)", description = "APIs tra cứu dược liệu công khai")
public class HerbController {

    private final HerbService herbService;

    public HerbController(HerbService herbService) {
        this.herbService = herbService;
    }

    @GetMapping
    @Operation(summary = "Danh sách dược liệu", description = "Lấy danh sách dược liệu phân trang")
    public ResponseEntity<ApiResponse<Page<HerbResponse>>> getAllHerbs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        Page<HerbResponse> herbs = herbService.getAllHerbs(page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(herbs));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết dược liệu", description = "Lấy thông tin chi tiết một dược liệu")
    public ResponseEntity<ApiResponse<HerbResponse>> getHerbById(@PathVariable Long id) {
        HerbResponse herb = herbService.getHerbById(id);
        return ResponseEntity.ok(ApiResponse.success(herb));
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm dược liệu", description = "Tìm kiếm dược liệu theo từ khóa")
    public ResponseEntity<ApiResponse<List<HerbResponse>>> searchHerbs(
            @RequestParam String keyword) {
        List<HerbResponse> herbs = herbService.searchHerbs(keyword);
        return ResponseEntity.ok(ApiResponse.success(herbs));
    }
}
