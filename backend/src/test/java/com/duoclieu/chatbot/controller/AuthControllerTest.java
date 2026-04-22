package com.duoclieu.chatbot.controller;

import com.duoclieu.chatbot.dto.request.LoginRequest;
import com.duoclieu.chatbot.dto.request.RegisterRequest;
import com.duoclieu.chatbot.dto.response.AuthResponse;
import com.duoclieu.chatbot.exception.BadRequestException;
import com.duoclieu.chatbot.security.TokenProvider;
import com.duoclieu.chatbot.security.CustomUserDetailsService;
import com.duoclieu.chatbot.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController Tests")
@SuppressWarnings("null")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private TokenProvider tokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private AuthResponse createSampleAuthResponse() {
        return AuthResponse.builder()
                .accessToken("test-access-token")
                .refreshToken("test-refresh-token")
                .tokenType("Bearer")
                .expiresIn(900000L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .roles(List.of("ROLE_USER"))
                .build();
    }

    @Test
    @DisplayName("POST /api/auth/login - Đăng nhập thành công")
    void login_ShouldReturnAuthResponse() throws Exception {
        LoginRequest request = new LoginRequest("testuser", "password123");
        when(authService.login(any(LoginRequest.class))).thenReturn(createSampleAuthResponse());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("test-access-token"))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("POST /api/auth/login - Sai mật khẩu")
    void login_WithWrongCredentials_ShouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest("testuser", "wrongpassword");
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/auth/login - Validation: username trống")
    void login_WithEmptyUsername_ShouldReturn400() throws Exception {
        LoginRequest request = new LoginRequest("", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register - Đăng ký thành công")
    void register_ShouldReturnCreated() throws Exception {
        RegisterRequest request = new RegisterRequest("newuser", "new@example.com", "password123", "New User");
        when(authService.register(any(RegisterRequest.class))).thenReturn(createSampleAuthResponse());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists());
    }

    @Test
    @DisplayName("POST /api/auth/register - Username đã tồn tại")
    void register_WithExistingUsername_ShouldReturn400() throws Exception {
        RegisterRequest request = new RegisterRequest("existing", "new@example.com", "password123", "User");
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new BadRequestException("Tên đăng nhập đã tồn tại"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
