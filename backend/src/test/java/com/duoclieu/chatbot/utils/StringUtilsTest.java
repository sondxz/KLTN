package com.duoclieu.chatbot.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StringUtils Unit Tests")
class StringUtilsTest {

    @Test
    @DisplayName("isBlank - null trả về true")
    void isBlank_Null_ReturnsTrue() {
        assertThat(StringUtils.isBlank(null)).isTrue();
    }

    @Test
    @DisplayName("isBlank - chuỗi rỗng trả về true")
    void isBlank_Empty_ReturnsTrue() {
        assertThat(StringUtils.isBlank("")).isTrue();
        assertThat(StringUtils.isBlank("   ")).isTrue();
    }

    @Test
    @DisplayName("isBlank - chuỗi có nội dung trả về false")
    void isBlank_NonEmpty_ReturnsFalse() {
        assertThat(StringUtils.isBlank("hello")).isFalse();
    }

    @Test
    @DisplayName("isNotBlank - ngược lại isBlank")
    void isNotBlank_ShouldBeInverse() {
        assertThat(StringUtils.isNotBlank("hello")).isTrue();
        assertThat(StringUtils.isNotBlank(null)).isFalse();
    }

    @Test
    @DisplayName("truncate - cắt chuỗi đúng độ dài")
    void truncate_ShouldCutAtMaxLength() {
        assertThat(StringUtils.truncate("Hello World", 5)).isEqualTo("Hello...");
        assertThat(StringUtils.truncate("Hi", 10)).isEqualTo("Hi");
        assertThat(StringUtils.truncate(null, 10)).isNull();
    }

    @Test
    @DisplayName("sanitizeSearchQuery - loại bỏ ký tự đặc biệt")
    void sanitizeSearchQuery_ShouldRemoveSpecialChars() {
        assertThat(StringUtils.sanitizeSearchQuery("nghệ vàng!@#")).isEqualTo("nghệ vàng");
        assertThat(StringUtils.sanitizeSearchQuery("  hello  world  ")).isEqualTo("hello world");
        assertThat(StringUtils.sanitizeSearchQuery(null)).isEmpty();
    }

    @Test
    @DisplayName("toSlug - chuyển tiếng Việt thành slug")
    void toSlug_ShouldConvertVietnamese() {
        assertThat(StringUtils.toSlug("Nghệ vàng")).isEqualTo("nghe-vang");
        assertThat(StringUtils.toSlug("Sâm Ngọc Linh")).isEqualTo("sam-ngoc-linh");
        assertThat(StringUtils.toSlug("Đinh lăng")).isEqualTo("dinh-lang");
        assertThat(StringUtils.toSlug(null)).isEmpty();
    }
}
