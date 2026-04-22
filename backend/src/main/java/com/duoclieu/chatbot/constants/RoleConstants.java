package com.duoclieu.chatbot.constants;

/**
 * Hằng số vai trò người dùng trong hệ thống.
 */
public final class RoleConstants {

    private RoleConstants() {
        // Không cho phép khởi tạo
    }

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public static final String HAS_ROLE_ADMIN = "hasRole('ADMIN')";
    public static final String HAS_ROLE_USER = "hasRole('USER')";
}
