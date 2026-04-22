package com.duoclieu.chatbot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HerbRequest {

    @NotBlank(message = "Tên dược liệu không được để trống")
    @Size(max = 200, message = "Tên dược liệu tối đa 200 ký tự")
    private String name;

    @Size(max = 200, message = "Tên khoa học tối đa 200 ký tự")
    private String scientificName;

    @Size(max = 100, message = "Họ thực vật tối đa 100 ký tự")
    private String family;

    private String description;

    private String usages;

    private String indication;

    private String contraindication;

    @Size(max = 100, message = "Chi tối đa 100 ký tự")
    private String genus;

    private String partsUsed;

    private String distribution;

    private String preparation;

    private String sideEffects;

    @Size(max = 500, message = "URL ảnh tối đa 500 ký tự")
    private String imageUrl;

    @Size(max = 500, message = "URL nguồn gốc tối đa 500 ký tự")
    private String sourceUrl;
}
