package com.duoclieu.chatbot.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Đảm bảo các PostgreSQL extension cần thiết được cài khi app khởi động.
 * - unaccent: cho phép tìm kiếm không dấu tiếng Việt (nghe vang → Nghệ vàng)
 */
@Component
@Profile("!test")
public class DatabaseExtensionInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseExtensionInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseExtensionInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void installExtensions() {
        try {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS unaccent");
            log.info("[DBInit] PostgreSQL extension 'unaccent' is ready.");
        } catch (Exception e) {
            log.warn("[DBInit] Could not install 'unaccent' extension (may need superuser): {}", e.getMessage());
            log.warn("[DBInit] Search without diacritics (e.g. 'nghe vang') will not work. " +
                    "Run: CREATE EXTENSION IF NOT EXISTS unaccent; as superuser in psql.");
        }
    }
}
