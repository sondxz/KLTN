package com.duoclieu.chatbot.enums;

/**
 * Nhà cung cấp xác thực người dùng.
 */
public enum AuthProvider {
    LOCAL, // Đăng nhập bằng username/password
    GOOGLE, // Đăng nhập bằng Google OAuth2
    GITHUB // Đăng nhập bằng GitHub OAuth2
}
