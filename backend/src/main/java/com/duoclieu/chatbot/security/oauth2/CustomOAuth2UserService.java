package com.duoclieu.chatbot.security.oauth2;

import com.duoclieu.chatbot.entity.Role;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.enums.AuthProvider;
import com.duoclieu.chatbot.enums.RoleName;
import com.duoclieu.chatbot.repository.RoleRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Xử lý thông tin user trả về từ OAuth2 provider.
 * Tạo mới hoặc cập nhật user trong database.
 */
@Service
@SuppressWarnings("null")
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);
    private static final String GITHUB_EMAILS_API = "https://api.github.com/user/emails";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public CustomOAuth2UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest oAuth2UserRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(oAuth2UserRequest);

        try {
            return processOAuth2User(oAuth2UserRequest, oAuth2User);
        } catch (OAuth2AuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error processing OAuth2 user: {}", ex.getMessage());
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("processing_error"),
                    ex.getMessage(), ex);
        }
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest oAuth2UserRequest, OAuth2User oAuth2User) {
        String registrationId = oAuth2UserRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());

        // GitHub có thể không trả về email nếu user để private → gọi /user/emails API
        if ("github".equals(registrationId)) {
            Object emailObj = attributes.get("email");
            if (emailObj == null || emailObj.toString().isBlank()) {
                String accessToken = oAuth2UserRequest.getAccessToken().getTokenValue();
                String githubEmail = fetchGitHubPrimaryEmail(accessToken);
                if (githubEmail != null) {
                    attributes.put("email", githubEmail);
                    log.info("Fetched GitHub primary email via /user/emails: {}", githubEmail);
                } else {
                    // Fallback: dùng GitHub noreply email (unique và stable)
                    Object idObj = attributes.get("id");
                    Object loginObj = attributes.get("login");
                    String noreplyEmail = idObj + "+" + loginObj + "@users.noreply.github.com";
                    attributes.put("email", noreplyEmail);
                    log.info("Using GitHub noreply email fallback: {}", noreplyEmail);
                }
            }
        }

        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, attributes);

        if (userInfo.getEmail() == null || userInfo.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_found"),
                    "Email không tìm thấy từ tài khoản " + registrationId
                            + ". Vui lòng đặt email public trong cài đặt.");
        }

        AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase());
        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());

        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Cập nhật thông tin mới nhất
            if (userInfo.getName() != null) {
                user.setFullName(userInfo.getName());
            }
            if (userInfo.getImageUrl() != null) {
                user.setAvatarUrl(userInfo.getImageUrl());
            }
            user.setProvider(provider);
            user.setProviderAccountId(userInfo.getId());
            user = userRepository.save(user);
            log.info("Updated OAuth2 user: {}", user.getEmail());
        } else {
            user = registerNewOAuth2User(userInfo, provider);
            log.info("Registered new OAuth2 user: {}", user.getEmail());
        }

        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                oAuth2UserRequest.getClientRegistration()
                        .getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName());
    }

    private User registerNewOAuth2User(OAuth2UserInfo userInfo, AuthProvider provider) {
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error("role_not_found"),
                        "Không tìm thấy vai trò mặc định"));

        // Tạo username duy nhất từ email
        String baseUsername = userInfo.getEmail().split("@")[0]
                + "_" + provider.name().toLowerCase();
        String username = baseUsername;
        int counter = 1;
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter++;
        }

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        User user = User.builder()
                .username(username)
                .email(userInfo.getEmail())
                .fullName(userInfo.getName() != null ? userInfo.getName() : username)
                .avatarUrl(userInfo.getImageUrl())
                .password("{oauth2}" + UUID.randomUUID()) // placeholder, không dùng để login
                .provider(provider)
                .providerAccountId(userInfo.getId())
                .enabled(true)
                .roles(roles)
                .build();

        return userRepository.save(user);
    }

    /**
     * Gọi GitHub API /user/emails để lấy primary email khi email bị private.
     */
    private String fetchGitHubPrimaryEmail(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.set("Accept", "application/vnd.github+json");
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    GITHUB_EMAILS_API,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            List<Map<String, Object>> emails = response.getBody();
            if (emails == null || emails.isEmpty()) return null;

            // ưu tiên: primary + verified
            return emails.stream()
                    .filter(e -> Boolean.TRUE.equals(e.get("primary"))
                            && Boolean.TRUE.equals(e.get("verified")))
                    .map(e -> (String) e.get("email"))
                    .findFirst()
                    // fallback: verified
                    .orElseGet(() -> emails.stream()
                            .filter(e -> Boolean.TRUE.equals(e.get("verified")))
                            .map(e -> (String) e.get("email"))
                            .findFirst()
                            .orElse(null));
        } catch (Exception ex) {
            log.warn("Could not fetch GitHub emails: {}", ex.getMessage());
            return null;
        }
    }
}
