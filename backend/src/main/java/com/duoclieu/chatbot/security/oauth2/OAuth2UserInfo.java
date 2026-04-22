package com.duoclieu.chatbot.security.oauth2;

import java.util.Map;

/**
 * Lớp trừu tượng chứa thông tin user từ OAuth2 provider.
 */
public abstract class OAuth2UserInfo {

    protected Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public abstract String getId();

    public abstract String getName();

    public abstract String getEmail();

    public abstract String getImageUrl();
}
