package com.duoclieu.chatbot.security.oauth2;

import com.duoclieu.chatbot.entity.RefreshToken;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.repository.RefreshTokenRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import com.duoclieu.chatbot.security.TokenProvider;
import com.duoclieu.chatbot.utils.CookieUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Xử lý sau khi đăng nhập OAuth2 thành công.
 * Tạo JWT token và redirect về frontend kèm token.
 */
@Component
@SuppressWarnings("null")
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

        private static final Logger log = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);
        private static final String FRONTEND_REDIRECT_URI = "http://localhost:5173/oauth2/redirect";

        private final TokenProvider tokenProvider;
        private final UserRepository userRepository;
        private final RefreshTokenRepository refreshTokenRepository;
        private final HttpCookieOAuth2AuthorizationRequestRepository cookieRepo;

        public OAuth2AuthenticationSuccessHandler(
                        TokenProvider tokenProvider,
                        UserRepository userRepository,
                        RefreshTokenRepository refreshTokenRepository,
                        HttpCookieOAuth2AuthorizationRequestRepository cookieRepo) {
                this.tokenProvider = tokenProvider;
                this.userRepository = userRepository;
                this.refreshTokenRepository = refreshTokenRepository;
                this.cookieRepo = cookieRepo;
        }

        @Override
        @Transactional
        public void onAuthenticationSuccess(HttpServletRequest request,
                        HttpServletResponse response,
                        Authentication authentication) throws IOException {
                String targetUrl = determineTargetUrl(request, response, authentication);
                clearAuthenticationAttributes(request, response);
                getRedirectStrategy().sendRedirect(request, response, targetUrl);
        }

        @Override
        protected String determineTargetUrl(HttpServletRequest request,
                        HttpServletResponse response,
                        Authentication authentication) {
                OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

                String emailRaw = (String) oAuth2User.getAttributes().get("email");
                final String email = (emailRaw != null) ? emailRaw : oAuth2User.getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found after OAuth2 login: " + email));

                // Tạo JWT access token
                String accessToken = tokenProvider.generateAccessToken(user.getUsername());

                // Tạo refresh token
                refreshTokenRepository.deleteByUserId(user.getId());
                RefreshToken refreshToken = RefreshToken.builder()
                                .user(user)
                                .token(UUID.randomUUID().toString())
                                .expiryDate(Instant.now().plusMillis(tokenProvider.getRefreshTokenExpiration()))
                                .build();
                Objects.requireNonNull(refreshTokenRepository.save(refreshToken));

                // Thu thập roles
                String roles = user.getRoles().stream()
                                .map(role -> role.getName().name())
                                .collect(Collectors.joining(","));

                log.info("OAuth2 login success for user: {}", user.getUsername());

                // Lấy redirect_uri từ cookie nếu có, hoặc dùng mặc định
                String redirectUri = CookieUtils.getCookie(request,
                                HttpCookieOAuth2AuthorizationRequestRepository.REDIRECT_URI_PARAM_COOKIE_NAME)
                                .map(cookie -> cookie.getValue())
                                .filter(StringUtils::hasText)
                                .orElse(FRONTEND_REDIRECT_URI);

                return UriComponentsBuilder.fromUriString(redirectUri)
                                .queryParam("accessToken", accessToken)
                                .queryParam("refreshToken", refreshToken.getToken())
                                .queryParam("username", user.getUsername())
                                .queryParam("email", user.getEmail())
                                .queryParam("fullName", user.getFullName() != null ? user.getFullName() : "")
                                .queryParam("avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "")
                                .queryParam("roles", roles)
                                .build().toUriString();
        }

        protected void clearAuthenticationAttributes(HttpServletRequest request,
                        HttpServletResponse response) {
                super.clearAuthenticationAttributes(request);
                cookieRepo.removeAuthorizationRequestCookies(request, response);
        }
}
