package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.request.LoginRequest;
import com.duoclieu.chatbot.dto.request.RegisterRequest;
import com.duoclieu.chatbot.dto.response.AuthResponse;
import com.duoclieu.chatbot.entity.Role;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.entity.RefreshToken;
import com.duoclieu.chatbot.enums.RoleName;
import com.duoclieu.chatbot.exception.BadRequestException;
import com.duoclieu.chatbot.repository.RefreshTokenRepository;
import com.duoclieu.chatbot.repository.RoleRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import com.duoclieu.chatbot.security.TokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
@SuppressWarnings("null")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;
    private Role userRole;

    @BeforeEach
    void setUp() {
        userRole = new Role();
        userRole.setId(1);
        userRole.setName(RoleName.ROLE_USER);

        sampleUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .fullName("Test User")
                .enabled(true)
                .roles(Set.of(userRole))
                .build();
    }

    @Test
    @DisplayName("login - Đăng nhập thành công")
    void login_ShouldReturnAuthResponse() {
        LoginRequest request = new LoginRequest("testuser", "password123");
        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(tokenProvider.generateAccessToken(authentication)).thenReturn("access-token");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(tokenProvider.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(tokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("register - Đăng ký thành công")
    void register_ShouldCreateUserAndReturnAuthResponse() {
        RegisterRequest request = new RegisterRequest("newuser", "new@example.com", "password123", "New User");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(tokenProvider.generateAccessToken(anyString())).thenReturn("access-token");
        when(tokenProvider.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(tokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register - Lỗi khi username đã tồn tại")
    void register_WhenUsernameExists_ShouldThrowException() {
        RegisterRequest request = new RegisterRequest("existinguser", "new@example.com", "password123", "User");

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Tên đăng nhập đã tồn tại");
    }

    @Test
    @DisplayName("register - Lỗi khi email đã tồn tại")
    void register_WhenEmailExists_ShouldThrowException() {
        RegisterRequest request = new RegisterRequest("newuser", "existing@example.com", "password123", "User");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email đã được sử dụng");
    }

    @Test
    @DisplayName("logout - Đăng xuất thành công")
    void logout_ShouldDeleteRefreshTokens() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));

        authService.logout("testuser");

        verify(refreshTokenRepository).deleteByUserId(1L);
    }
}
