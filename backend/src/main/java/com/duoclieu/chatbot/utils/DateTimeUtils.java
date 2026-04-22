package com.duoclieu.chatbot.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Utility class cho xử lý thời gian.
 */
public final class DateTimeUtils {

    private DateTimeUtils() {
    }

    public static final String TIMEZONE_VIETNAM = "Asia/Ho_Chi_Minh";
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATETIME_FORMAT = "dd/MM/yyyy HH:mm:ss";
    public static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_FORMAT);

    /**
     * Lấy thời gian hiện tại theo múi giờ Việt Nam.
     */
    public static LocalDateTime nowVietnam() {
        return LocalDateTime.now(ZoneId.of(TIMEZONE_VIETNAM));
    }

    /**
     * Format ngày theo dạng dd/MM/yyyy.
     */
    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null)
            return "";
        return dateTime.format(DATE_FORMATTER);
    }

    /**
     * Format ngày giờ theo dạng dd/MM/yyyy HH:mm:ss.
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null)
            return "";
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * Kiểm tra thời gian đã hết hạn chưa.
     */
    public static boolean isExpired(LocalDateTime expiryTime) {
        if (expiryTime == null)
            return true;
        return LocalDateTime.now().isAfter(expiryTime);
    }
}
