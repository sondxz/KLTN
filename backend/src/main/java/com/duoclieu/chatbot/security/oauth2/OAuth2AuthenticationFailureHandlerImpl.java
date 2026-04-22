package com.duoclieu.chatbot.security.oauth2;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Xử lý khi đăng nhập OAuth2 thất bại.
 * Redirect về trang login với thông báo lỗi.
 */
@Component
public class OAuth2AuthenticationFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

    private final HttpCookieOAuth2AuthorizationRequestRepository cookieRepo;

    public OAuth2AuthenticationFailureHandlerImpl(HttpCookieOAuth2AuthorizationRequestRepository cookieRepo) {
        this.cookieRepo = cookieRepo;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                         HttpServletResponse response,
                                         AuthenticationException exception) throws IOException {
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:5173/login")
                .queryParam("error", URLEncoder.encode(
                        exception.getLocalizedMessage(), StandardCharsets.UTF_8))
                .build().toUriString();

        cookieRepo.removeAuthorizationRequestCookies(request, response);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
