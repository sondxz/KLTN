package com.duoclieu.chatbot.config;

import com.duoclieu.chatbot.entity.Herb;
import com.duoclieu.chatbot.entity.HerbEmbedding;
import com.duoclieu.chatbot.repository.HerbEmbeddingRepository;
import com.duoclieu.chatbot.repository.HerbRepository;
import com.duoclieu.chatbot.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tự động tạo embedding cho tất cả herbs chưa có embedding khi backend khởi động.
 * Chạy một lần khi app start, không block luồng chính (chạy async nền).
 *
 * Logic:
 * - Nếu herb chưa có bất kỳ embedding nào → tạo mới
 * - Nếu herb đã có embedding → bỏ qua (tránh tạo trùng)
 */
@Component
@Profile("!test")
public class EmbeddingInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingInitializer.class);

    private final HerbRepository herbRepository;
    private final HerbEmbeddingRepository herbEmbeddingRepository;
    private final EmbeddingService embeddingService;

    public EmbeddingInitializer(HerbRepository herbRepository,
                                 HerbEmbeddingRepository herbEmbeddingRepository,
                                 EmbeddingService embeddingService) {
        this.herbRepository = herbRepository;
        this.herbEmbeddingRepository = herbEmbeddingRepository;
        this.embeddingService = embeddingService;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Chạy asynchronously để không chặn app startup
        Thread embeddingThread = new Thread(this::generateMissingEmbeddings, "embedding-init");
        embeddingThread.setDaemon(true);
        embeddingThread.start();
    }

    private void generateMissingEmbeddings() {
        try {
            List<Herb> herbs = herbRepository.findAll();
            if (herbs.isEmpty()) {
                log.info("[EmbeddingInit] No herbs found in database, skipping.");
                return;
            }

            int created = 0;
            int skipped = 0;

            for (Herb herb : herbs) {
                List<HerbEmbedding> existing = herbEmbeddingRepository.findByHerbId(herb.getId());
                if (existing.isEmpty()) {
                    log.info("[EmbeddingInit] Creating embeddings for herb: {} (id={})", herb.getName(), herb.getId());
                    try {
                        embeddingService.createAndSaveHerbEmbedding(herb);
                        created++;
                        // Delay nhỏ tránh rate limit Gemini API
                        Thread.sleep(500);
                    } catch (Exception e) {
                        log.error("[EmbeddingInit] Failed to create embedding for herb {}: {}",
                                herb.getName(), e.getMessage());
                    }
                } else {
                    log.debug("[EmbeddingInit] Herb '{}' already has {} embeddings, skipping.",
                            herb.getName(), existing.size());
                    skipped++;
                }
            }

            log.info("[EmbeddingInit] Done. Created embeddings for {} herbs, skipped {} herbs.",
                    created, skipped);

        } catch (Exception e) {
            log.error("[EmbeddingInit] Unexpected error during embedding initialization: {}", e.getMessage(), e);
        }
    }
}
