package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.repository.HerbEmbeddingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service tìm kiếm vector gần nhất sử dụng pgvector (cosine similarity tại tầng DB)
 */
@Service
public class VectorSearchService {

    private static final Logger log = LoggerFactory.getLogger(VectorSearchService.class);

    private final HerbEmbeddingRepository herbEmbeddingRepository;
    private final VectorDatabaseCapabilityService vectorDatabaseCapabilityService;

    public VectorSearchService(HerbEmbeddingRepository herbEmbeddingRepository,
                               VectorDatabaseCapabilityService vectorDatabaseCapabilityService) {
        this.herbEmbeddingRepository = herbEmbeddingRepository;
        this.vectorDatabaseCapabilityService = vectorDatabaseCapabilityService;
    }

    /**
     * Tìm top-k chunks gần nhất với query embedding sử dụng pgvector native query.
     * Cosine similarity được tính trực tiếp tại tầng DB với HNSW index.
     */
    public List<SearchResult> searchTopK(float[] queryEmbedding, int topK) {
        if (queryEmbedding == null || queryEmbedding.length == 0 || topK <= 0) {
            return Collections.emptyList();
        }

        if (!vectorDatabaseCapabilityService.isPgVectorReady()) {
            return Collections.emptyList();
        }

        String queryVector = floatArrayToVectorString(queryEmbedding);
        List<Object[]> results;
        try {
            results = herbEmbeddingRepository.findTopKSimilar(queryVector, topK);
        } catch (Exception ex) {
            log.warn("Vector search failed, fallback will be used. reason={}", ex.getMessage());
            return Collections.emptyList();
        }

        if (results.isEmpty()) {
            log.warn("No similar embeddings found in database");
            return Collections.emptyList();
        }

        return results.stream()
                .map(row -> new SearchResult(
                        ((Number) row[0]).longValue(),
                        ((Number) row[1]).longValue(),
                        (String) row[2],
                        ((Number) row[3]).doubleValue()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Chuyển float array sang định dạng pgvector string: [0.1,0.2,0.3]
     */
    static String floatArrayToVectorString(float[] floats) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < floats.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(floats[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Record chứa kết quả tìm kiếm
     */
    public record SearchResult(Long embeddingId, Long herbId, String chunkText, double similarity) {
    }
}
