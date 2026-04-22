package com.duoclieu.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class VectorDatabaseCapabilityService {

    private static final Logger log = LoggerFactory.getLogger(VectorDatabaseCapabilityService.class);

    private final JdbcTemplate jdbcTemplate;

    private volatile Boolean pgVectorReady;

    public VectorDatabaseCapabilityService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isPgVectorReady() {
        if (pgVectorReady != null) {
            return pgVectorReady;
        }

        synchronized (this) {
            if (pgVectorReady != null) {
                return pgVectorReady;
            }

            try {
                Boolean hasVectorType = jdbcTemplate.queryForObject(
                        "SELECT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'vector')",
                        Boolean.class);

                Boolean hasEmbeddingColumn = jdbcTemplate.queryForObject(
                        "SELECT EXISTS (" +
                                "SELECT 1 FROM information_schema.columns " +
                                "WHERE table_schema = 'public' AND table_name = 'herb_embeddings' AND column_name = 'embedding'" +
                                ")",
                        Boolean.class);

                pgVectorReady = Boolean.TRUE.equals(hasVectorType) && Boolean.TRUE.equals(hasEmbeddingColumn);

                if (!pgVectorReady) {
                    log.warn("pgvector is not ready (missing vector type or herb_embeddings.embedding). Falling back to non-vector flow.");
                }
            } catch (Exception ex) {
                pgVectorReady = false;
                log.warn("Could not detect pgvector capability, fallback will be used. reason={}", ex.getMessage());
            }

            return pgVectorReady;
        }
    }
}
