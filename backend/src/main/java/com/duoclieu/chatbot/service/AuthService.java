package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.request.LoginRequest;
import com.duoclieu.chatbot.dto.request.RefreshTokenRequest;
import com.duoclieu.chatbot.dto.request.RegisterRequest;
import com.duoclieu.chatbot.dto.response.AuthResponse;
import com.duoclieu.chatbot.entity.RefreshToken;
import com.duoclieu.chatbot.entity.Role;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.enums.RoleName;
import com.duoclieu.chatbot.exception.BadRequestException;
import com.duoclieu.chatbot.exception.UnauthorizedException;
import com.duoclieu.chatbot.repository.RefreshTokenRepository;
import com.duoclieu.chatbot.repository.RoleRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import com.duoclieu.chatbot.security.TokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.duoclieu.chatbot.constants.AppConstants;
import com.duoclieu.chatbot.constants.MessageConstants;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            TokenProvider tokenProvider,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()));

        String accessToken = tokenProvider.generateAccessToken(authentication);
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException(MessageConstants.USER_NOT_FOUND));

        // Create refresh token
        String refreshToken = createRefreshToken(user);

        log.info("User logged in: {}", user.getUsername());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException(MessageConstants.USERNAME_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException(MessageConstants.EMAIL_EXISTS);
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy role mặc định: " + RoleName.ROLE_USER));

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .enabled(true)
                .roles(Set.of(userRole))
                .build();

        user = Objects.requireNonNull(userRepository.save(user));

        String accessToken = tokenProvider.generateAccessToken(user.getUsername());
        String refreshToken = createRefreshToken(user);

        log.info("New user registered: {}", user.getUsername());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String inputRefreshToken = request.getRefreshToken();
        RefreshToken refreshToken = refreshTokenRepository.findByToken(inputRefreshToken)
                .orElseThrow(() -> {
                    log.warn("Refresh token not found. token={}", maskToken(inputRefreshToken));
                    return new UnauthorizedException(MessageConstants.INVALID_REFRESH_TOKEN);
                });

        if (refreshToken.isExpired()) {
            log.warn(
                    "Refresh token expired. user={}, token={}, expiryDate={}, now={}",
                    refreshToken.getUser() != null ? refreshToken.getUser().getUsername() : "unknown",
                    maskToken(refreshToken.getToken()),
                    refreshToken.getExpiryDate(),
                    Instant.now());
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedException(MessageConstants.EXPIRED_REFRESH_TOKEN);
        }

        User user = refreshToken.getUser();
        String newAccessToken = tokenProvider.generateAccessToken(user.getUsername());

        // Rotate refresh token
        refreshTokenRepository.delete(refreshToken);
        String newRefreshToken = createRefreshToken(user);

        log.info("Token refreshed for user: {}", user.getUsername());

        return buildAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException(MessageConstants.USER_NOT_FOUND));
        refreshTokenRepository.deleteByUserId(user.getId());
        log.info("User logged out: {}", username);
    }

    private String createRefreshToken(User user) {
        // Delete old refresh tokens for this user
        refreshTokenRepository.deleteByUserId(user.getId());

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(tokenProvider.getRefreshTokenExpiration()))
                .build();

        Objects.requireNonNull(refreshTokenRepository.save(refreshToken));
        return refreshToken.getToken();
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(AppConstants.TOKEN_TYPE_BEARER)
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toList()))
                .build();
    }

    private String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "<empty>";
        }
        if (token.length() <= 12) {
            return "***";
        }
        return token.substring(0, 6) + "..." + token.substring(token.length() - 4);
    }
}
