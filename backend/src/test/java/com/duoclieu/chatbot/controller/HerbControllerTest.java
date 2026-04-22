package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.exception.ResourceNotFoundException;
import com.duoclieu.chatbot.security.TokenProvider;
import com.duoclieu.chatbot.security.CustomUserDetailsService;
import com.duoclieu.chatbot.service.HerbService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

@WebMvcTest(HerbController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("HerbController Tests")
@SuppressWarnings("null")
class HerbControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HerbService herbService;

    @MockBean
    private TokenProvider tokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private HerbResponse createSampleResponse() {
        return HerbResponse.builder()
                .id(1L)
                .name("Nghệ vàng")
                .scientificName("Curcuma longa")
                .family("Zingiberaceae")
                .description("Nghệ vàng là cây thảo sống lâu năm")
                .usages("Chữa đau dạ dày")
                .imageUrl("/images/herbs/nghe-vang.jpg")
                .build();
    }

    @Test
    @DisplayName("GET /api/herbs - Danh sách dược liệu phân trang")
    void getAllHerbs_ShouldReturnPaginatedList() throws Exception {
        Page<HerbResponse> page = new PageImpl<>(List.of(createSampleResponse()));
        when(herbService.getAllHerbs(anyInt(), anyInt(), anyString())).thenReturn(page);

        mockMvc.perform(get("/api/herbs")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Nghệ vàng"))
                .andExpect(jsonPath("$.data.content[0].scientificName").value("Curcuma longa"));
    }

    @Test
    @DisplayName("GET /api/herbs/{id} - Chi tiết dược liệu")
    void getHerbById_ShouldReturnHerbDetail() throws Exception {
        when(herbService.getHerbById(1L)).thenReturn(createSampleResponse());

        mockMvc.perform(get("/api/herbs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Nghệ vàng"))
                .andExpect(jsonPath("$.data.imageUrl").value("/images/herbs/nghe-vang.jpg"));
    }

    @Test
    @DisplayName("GET /api/herbs/{id} - 404 khi không tìm thấy")
    void getHerbById_WhenNotFound_ShouldReturn404() throws Exception {
        when(herbService.getHerbById(99L))
                .thenThrow(new ResourceNotFoundException("Dược liệu", "id", 99L));

        mockMvc.perform(get("/api/herbs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /api/herbs/search - Tìm kiếm dược liệu")
    void searchHerbs_ShouldReturnResults() throws Exception {
        when(herbService.searchHerbs("nghệ")).thenReturn(List.of(createSampleResponse()));

        mockMvc.perform(get("/api/herbs/search")
                .param("keyword", "nghệ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Nghệ vàng"));
    }
}
