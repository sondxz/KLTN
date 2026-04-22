package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.request.HerbRequest;
import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.entity.Herb;
import com.duoclieu.chatbot.exception.ResourceNotFoundException;
import com.duoclieu.chatbot.mapper.HerbMapper;
import com.duoclieu.chatbot.repository.HerbEmbeddingRepository;
import com.duoclieu.chatbot.repository.HerbRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class HerbService {

    private static final Logger log = LoggerFactory.getLogger(HerbService.class);

    private final HerbRepository herbRepository;
    private final HerbEmbeddingRepository herbEmbeddingRepository;
    private final EmbeddingService embeddingService;
    private final HerbMapper herbMapper;

    public HerbService(HerbRepository herbRepository,
                       HerbEmbeddingRepository herbEmbeddingRepository,
                       EmbeddingService embeddingService,
                       HerbMapper herbMapper) {
        this.herbRepository = herbRepository;
        this.herbEmbeddingRepository = herbEmbeddingRepository;
        this.embeddingService = embeddingService;
        this.herbMapper = herbMapper;
    }

    /**
     * Lấy danh sách herbs phân trang
     */
    public Page<HerbResponse> getAllHerbs(int page, int size, String sortBy) {
        return herbRepository
                .findAll(PageRequest.of(page, size, Sort.by(sortBy).ascending()))
                .map(herbMapper::toResponse);
    }

    /**
     * Lấy herb theo ID
     */
    public HerbResponse getHerbById(Long id) {
        Long herbId = Objects.requireNonNull(id);
        Herb herb = herbRepository.findById(herbId)
                .orElseThrow(() -> new ResourceNotFoundException("Dược liệu", "id", id));
        return herbMapper.toResponse(herb);
    }

    /**
     * Tìm kiếm herbs theo keyword
     */
    public List<HerbResponse> searchHerbs(String keyword) {
        return herbRepository.searchByKeyword(keyword).stream()
                .map(herbMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Tạo herb mới (Admin)
     */
    @Transactional
    public HerbResponse createHerb(HerbRequest request) {
        Herb herb = herbMapper.toEntity(request);
        herb = Objects.requireNonNull(herbRepository.save(herb));

        // Tạo embedding cho herb mới
        try {
            embeddingService.createAndSaveHerbEmbedding(herb);
        } catch (Exception e) {
            log.warn("Failed to create embedding for herb {}: {}", herb.getName(), e.getMessage());
        }

        log.info("Created herb: {}", herb.getName());
        return herbMapper.toResponse(herb);
    }

    /**
     * Cập nhật herb (Admin)
     */
    @Transactional
    public HerbResponse updateHerb(Long id, HerbRequest request) {
        Long herbId = Objects.requireNonNull(id);
        Herb herb = herbRepository.findById(herbId)
                .orElseThrow(() -> new ResourceNotFoundException("Dược liệu", "id", id));

        herbMapper.updateEntity(herb, request);
        herb = Objects.requireNonNull(herbRepository.save(herb));

        // Cập nhật embedding
        try {
            herbEmbeddingRepository.deleteByHerbId(herbId);
            embeddingService.createAndSaveHerbEmbedding(herb);
        } catch (Exception e) {
            log.warn("Failed to update embedding for herb {}: {}", herb.getName(), e.getMessage());
        }

        log.info("Updated herb: {}", herb.getName());
        return herbMapper.toResponse(herb);
    }

    /**
     * Xóa herb (Admin)
     */
    @Transactional
    public void deleteHerb(Long id) {
        Long herbId = Objects.requireNonNull(id);
        Herb herb = herbRepository.findById(herbId)
                .orElseThrow(() -> new ResourceNotFoundException("Dược liệu", "id", id));

        herbEmbeddingRepository.deleteByHerbId(herbId);
        herbRepository.delete(herb);

        log.info("Deleted herb: {}", herb.getName());
    }

    /**
     * Tạo lại tất cả embeddings cho toàn bộ herbs (Admin)
     */
    @Transactional
    public int reEmbedAllHerbs() {
        List<Herb> allHerbs = herbRepository.findAll();
        int successCount = 0;

        // Xóa tất cả embeddings cũ
        herbEmbeddingRepository.deleteAll();
        log.info("Deleted all existing embeddings. Re-embedding {} herbs...", allHerbs.size());

        for (Herb herb : allHerbs) {
            try {
                embeddingService.createAndSaveHerbEmbedding(herb);
                successCount++;
                log.info("Re-embedded herb {}/{}: {}", successCount, allHerbs.size(), herb.getName());
            } catch (Exception e) {
                log.warn("Failed to re-embed herb {}: {}", herb.getName(), e.getMessage());
            }
        }

        log.info("Re-embedding completed: {}/{} herbs successful", successCount, allHerbs.size());
        return successCount;
    }
}
