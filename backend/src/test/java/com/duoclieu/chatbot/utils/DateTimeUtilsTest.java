package com.duoclieu.chatbot.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DateTimeUtils Unit Tests")
class DateTimeUtilsTest {

    @Test
    @DisplayName("nowVietnam - Trả về thời gian hiện tại")
    void nowVietnam_ShouldReturnCurrentTime() {
        LocalDateTime now = DateTimeUtils.nowVietnam();
        assertThat(now).isNotNull();
        assertThat(now).isBeforeOrEqualTo(LocalDateTime.now().plusHours(7));
    }

    @Test
    @DisplayName("formatDate - Format đúng định dạng dd/MM/yyyy")
    void formatDate_ShouldFormatCorrectly() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 6, 15, 10, 30, 0);
        String formatted = DateTimeUtils.formatDate(dateTime);
        assertThat(formatted).isEqualTo("15/06/2025");
    }

    @Test
    @DisplayName("formatDate - null trả về chuỗi rỗng")
    void formatDate_Null_ShouldReturnEmpty() {
        assertThat(DateTimeUtils.formatDate(null)).isEmpty();
    }

    @Test
    @DisplayName("formatDateTime - Format đúng định dạng dd/MM/yyyy HH:mm:ss")
    void formatDateTime_ShouldFormatCorrectly() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 6, 15, 10, 30, 45);
        String formatted = DateTimeUtils.formatDateTime(dateTime);
        assertThat(formatted).isEqualTo("15/06/2025 10:30:45");
    }

    @Test
    @DisplayName("isExpired - Thời gian quá khứ trả về true")
    void isExpired_PastTime_ShouldReturnTrue() {
        LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
        assertThat(DateTimeUtils.isExpired(pastTime)).isTrue();
    }

    @Test
    @DisplayName("isExpired - Thời gian tương lai trả về false")
    void isExpired_FutureTime_ShouldReturnFalse() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        assertThat(DateTimeUtils.isExpired(futureTime)).isFalse();
    }

    @Test
    @DisplayName("isExpired - null trả về true")
    void isExpired_Null_ShouldReturnTrue() {
        assertThat(DateTimeUtils.isExpired(null)).isTrue();
    }
}
