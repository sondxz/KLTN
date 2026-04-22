package com.duoclieu.chatbot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HerbResponse {

    private Long id;
    private String name;
    private String scientificName;
    private String family;
    private String description;
    private String usages;
    private String indication;
    private String contraindication;
    private String genus;
    private String partsUsed;
    private String distribution;
    private String preparation;
    private String sideEffects;
    private String imageUrl;
    private String sourceUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
