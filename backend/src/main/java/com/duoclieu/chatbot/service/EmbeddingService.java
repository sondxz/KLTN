package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.entity.Herb;
import com.duoclieu.chatbot.repository.HerbEmbeddingRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);
    private final WebClient webClient;
    private final HerbEmbeddingRepository herbEmbeddingRepository;
    private final VectorDatabaseCapabilityService vectorDatabaseCapabilityService;

    @Value("${app.cloudflare.api-key:123456}")
    private String cloudflareApiKey;

    @Value("${app.cloudflare.url:https://restless-poetry-0bc8.hoangsonnguyen204.workers.dev/embed}")
    private String cloudflareUrl;

    public EmbeddingService(WebClient.Builder webClientBuilder,
                            HerbEmbeddingRepository herbEmbeddingRepository,
                            VectorDatabaseCapabilityService vectorDatabaseCapabilityService) {
        this.webClient = webClientBuilder.build();
        this.herbEmbeddingRepository = herbEmbeddingRepository;
        this.vectorDatabaseCapabilityService = vectorDatabaseCapabilityService;
    }

    public float[] createEmbedding(String text) {
        try {
            Map<String, Object> requestBody = Map.of("text", List.of(text));
            JsonNode response = webClient.post()
                    .uri(cloudflareUrl)
                    .header("Authorization", "Bearer " + cloudflareApiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            JsonNode dataNode = response != null ? response.path("embeddings") : null;
            if (dataNode != null && dataNode.isArray() && !dataNode.isEmpty()) {
                JsonNode firstEmbedding = dataNode.get(0);
                float[] result = new float[firstEmbedding.size()];
                for (int i = 0; i < firstEmbedding.size(); i++) {
                    result[i] = (float) firstEmbedding.get(i).asDouble();
                }
                return result;
            }
            return new float[0];
        } catch (Exception e) {
            log.error("Embedding Error: {}", e.getMessage());
            return new float[0];
        }
    }

    @Transactional
    public void createAndSaveHerbEmbedding(Herb herb) {
        if (!vectorDatabaseCapabilityService.isPgVectorReady()) return;
        String fullText = herb.toFullText();
        float[] embedding = createEmbedding(fullText);
        if (embedding.length > 0) {
            herbEmbeddingRepository.saveWithEmbedding(herb.getId(), fullText, floatArrayToVectorString(embedding), "bge-m3", 0);
        }
    }

    private String floatArrayToVectorString(float[] floats) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < floats.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(floats[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
