package com.duoclieu.chatbot.security.oauth2;

import java.util.Map;

/**
 * Xử lý thông tin user trả về từ GitHub OAuth2.
 */
public class GithubOAuth2UserInfo extends OAuth2UserInfo {

    public GithubOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getId() {
        // GitHub trả về id dạng Integer
        Object id = attributes.get("id");
        return id != null ? String.valueOf(id) : null;
    }

    @Override
    public String getName() {
        // GitHub user có thể để trống "name" → fallback về "login" (username của GitHub)
        String name = (String) attributes.get("name");
        if (name == null || name.isBlank()) {
            return (String) attributes.get("login");
        }
        return name;
    }

    @Override
    public String getEmail() {
        // GitHub có thể trả về null nếu email được đặt là private
        return (String) attributes.get("email");
    }

    @Override
    public String getImageUrl() {
        return (String) attributes.get("avatar_url");
    }
}
