package com.duoclieu.chatbot.utils;

/**
 * Utility class cho xử lý chuỗi.
 */
public final class StringUtils {

    private StringUtils() {
    }

    /**
     * Kiểm tra chuỗi rỗng hoặc null.
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Kiểm tra chuỗi không rỗng.
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    /**
     * Cắt chuỗi với ellipsis.
     */
    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    /**
     * Chuẩn hóa chuỗi tìm kiếm (loại bỏ ký tự đặc biệt, trim).
     */
    public static String sanitizeSearchQuery(String query) {
        if (isBlank(query))
            return "";
        return query.trim()
                .replaceAll("[^\\p{L}\\p{N}\\s]", "")
                .replaceAll("\\s+", " ");
    }

    /**
     * Chuyển chuỗi thành slug (dạng URL-friendly).
     */
    public static String toSlug(String text) {
        if (isBlank(text))
            return "";
        return text.trim()
                .toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
