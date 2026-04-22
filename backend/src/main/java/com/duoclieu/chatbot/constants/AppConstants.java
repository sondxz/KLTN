package com.duoclieu.chatbot.constants;

/**
 * Hằng số cấu hình ứng dụng.
 */
public final class AppConstants {

    private AppConstants() {
    }

    // === Pagination ===
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "name";

    // === Chat ===
    public static final int TOP_K_RESULTS = 3;
    public static final int MAX_CHUNK_SIZE = 500;

    // === Token ===
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    // === Embedding ===
    public static final String EMBEDDING_MODEL = "gemini-embedding-001";
}
