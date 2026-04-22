package com.duoclieu.chatbot.integration;

import com.duoclieu.chatbot.dto.request.LoginRequest;
import com.duoclieu.chatbot.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests cho luồng chính của ứng dụng.
 * Yêu cầu: PostgreSQL đang chạy với database chatbot_duoclieu_test
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Integration Tests - API Flows")
@SuppressWarnings("null")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String accessToken;

    @Test
    @Order(1)
    @DisplayName("Đăng ký tài khoản mới")
    void registerUser_ShouldSucceed() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "integrationtest",
                "integration@test.com",
                "password123",
                "Integration Tester");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.username").value("integrationtest"))
                .andReturn();

        // Extract token for subsequent tests
        String responseBody = result.getResponse().getContentAsString();
        // Parse the token from response
        if (responseBody.contains("accessToken")) {
            int start = responseBody.indexOf("\"accessToken\":\"") + 15;
            int end = responseBody.indexOf("\"", start);
            accessToken = responseBody.substring(start, end);
        }
    }

    @Test
    @Order(2)
    @DisplayName("Đăng nhập với tài khoản vừa tạo")
    void loginUser_ShouldSucceed() throws Exception {
        LoginRequest request = new LoginRequest("integrationtest", "password123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.username").value("integrationtest"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        if (responseBody.contains("accessToken")) {
            int start = responseBody.indexOf("\"accessToken\":\"") + 15;
            int end = responseBody.indexOf("\"", start);
            accessToken = responseBody.substring(start, end);
        }
    }

    @Test
    @Order(3)
    @DisplayName("Đăng nhập sai mật khẩu")
    void loginUser_WrongPassword_ShouldFail() throws Exception {
        LoginRequest request = new LoginRequest("integrationtest", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(4)
    @DisplayName("Truy cập herbs API công khai")
    void getHerbs_PublicEndpoint_ShouldSucceed() throws Exception {
        mockMvc.perform(get("/api/herbs")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @Order(5)
    @DisplayName("Tìm kiếm herbs công khai")
    void searchHerbs_PublicEndpoint_ShouldSucceed() throws Exception {
        mockMvc.perform(get("/api/herbs/search")
                .param("keyword", "nghệ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(6)
    @DisplayName("Truy cập chat API cần authentication")
    void getChatHistory_WithoutAuth_ShouldReturn401Or403() throws Exception {
        mockMvc.perform(get("/api/chat/conversations"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @Order(7)
    @DisplayName("Truy cập chat sessions với token")
    void getChatSessions_WithAuth_ShouldSucceed() throws Exception {
        if (accessToken == null)
            return; // Skip if no token

        mockMvc.perform(get("/api/chat/conversations")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(8)
    @DisplayName("Truy cập admin API không có quyền")
    void adminEndpoint_WithoutAdminRole_ShouldReturn403() throws Exception {
        if (accessToken == null)
            return;

        mockMvc.perform(get("/api/admin/herbs")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @Order(9)
    @DisplayName("Đăng xuất")
    void logout_ShouldSucceed() throws Exception {
        if (accessToken == null)
            return;

        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
