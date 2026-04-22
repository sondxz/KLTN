package com.duoclieu.chatbot.mapper;

import com.duoclieu.chatbot.dto.request.HerbRequest;
import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.entity.Herb;
import org.springframework.stereotype.Component;

@Component
public class HerbMapper {

    public HerbResponse toResponse(Herb herb) {
        return HerbResponse.builder()
                .id(herb.getId())
                .name(herb.getName())
                .scientificName(herb.getScientificName())
                .family(herb.getFamily())
                .description(herb.getDescription())
                .usages(herb.getUsages())
                .indication(herb.getIndication())
                .contraindication(herb.getContraindication())
                .genus(herb.getGenus())
                .partsUsed(herb.getPartsUsed())
                .distribution(herb.getDistribution())
                .preparation(herb.getPreparation())
                .sideEffects(herb.getSideEffects())
                .imageUrl(herb.getImageUrl())
                .sourceUrl(herb.getSourceUrl())
                .createdAt(herb.getCreatedAt())
                .updatedAt(herb.getUpdatedAt())
                .build();
    }

    public Herb toEntity(HerbRequest request) {
        return Herb.builder()
                .name(request.getName())
                .scientificName(request.getScientificName())
                .family(request.getFamily())
                .description(request.getDescription())
                .usages(request.getUsages())
                .indication(request.getIndication())
                .contraindication(request.getContraindication())
                .genus(request.getGenus())
                .partsUsed(request.getPartsUsed())
                .distribution(request.getDistribution())
                .preparation(request.getPreparation())
                .sideEffects(request.getSideEffects())
                .imageUrl(request.getImageUrl())
                .sourceUrl(request.getSourceUrl())
                .build();
    }

    public void updateEntity(Herb herb, HerbRequest request) {
        herb.setName(request.getName());
        herb.setScientificName(request.getScientificName());
        herb.setFamily(request.getFamily());
        herb.setDescription(request.getDescription());
        herb.setUsages(request.getUsages());
        herb.setIndication(request.getIndication());
        herb.setContraindication(request.getContraindication());
        herb.setGenus(request.getGenus());
        herb.setPartsUsed(request.getPartsUsed());
        herb.setDistribution(request.getDistribution());
        herb.setPreparation(request.getPreparation());
        herb.setSideEffects(request.getSideEffects());
        herb.setImageUrl(request.getImageUrl());
        herb.setSourceUrl(request.getSourceUrl());
    }
}
