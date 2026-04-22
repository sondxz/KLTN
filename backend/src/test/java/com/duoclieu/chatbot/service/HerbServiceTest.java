package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.request.HerbRequest;
import com.duoclieu.chatbot.dto.response.HerbResponse;
import com.duoclieu.chatbot.entity.Herb;
import com.duoclieu.chatbot.exception.ResourceNotFoundException;
import com.duoclieu.chatbot.mapper.HerbMapper;
import com.duoclieu.chatbot.repository.HerbEmbeddingRepository;
import com.duoclieu.chatbot.repository.HerbRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HerbService Unit Tests")
@SuppressWarnings("null")
class HerbServiceTest {

    @Mock
    private HerbRepository herbRepository;

    @Mock
    private HerbEmbeddingRepository herbEmbeddingRepository;

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private HerbMapper herbMapper;

    @InjectMocks
    private HerbService herbService;

    private Herb sampleHerb;
    private HerbResponse sampleResponse;
    private HerbRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleHerb = Herb.builder()
                .id(1L)
                .name("Nghệ vàng")
                .scientificName("Curcuma longa")
                .family("Zingiberaceae")
                .description("Nghệ vàng là cây thảo sống lâu năm")
                .usages("Chữa đau dạ dày")
                .preparation("Bột nghệ 2-4g/ngày")
                .sideEffects("Không dùng cho người bị sỏi mật")
                .imageUrl("/images/herbs/nghe-vang.jpg")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleResponse = HerbResponse.builder()
                .id(1L)
                .name("Nghệ vàng")
                .scientificName("Curcuma longa")
                .family("Zingiberaceae")
                .description("Nghệ vàng là cây thảo sống lâu năm")
                .usages("Chữa đau dạ dày")
                .imageUrl("/images/herbs/nghe-vang.jpg")
                .build();

        sampleRequest = new HerbRequest();
        sampleRequest.setName("Nghệ vàng");
        sampleRequest.setScientificName("Curcuma longa");
        sampleRequest.setFamily("Zingiberaceae");
        sampleRequest.setDescription("Nghệ vàng là cây thảo sống lâu năm");
    }

    @Test
    @DisplayName("getAllHerbs - Trả về danh sách herbs phân trang")
    void getAllHerbs_ShouldReturnPagedHerbs() {
        Page<Herb> herbPage = new PageImpl<>(List.of(sampleHerb));
        when(herbRepository.findAll(any(PageRequest.class))).thenReturn(herbPage);
        when(herbMapper.toResponse(any(Herb.class))).thenReturn(sampleResponse);

        Page<HerbResponse> result = herbService.getAllHerbs(0, 10, "name");

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Nghệ vàng");
        verify(herbRepository).findAll(PageRequest.of(0, 10, Sort.by("name").ascending()));
    }

    @Test
    @DisplayName("getHerbById - Trả về herb khi tìm thấy")
    void getHerbById_WhenFound_ShouldReturnHerb() {
        when(herbRepository.findById(1L)).thenReturn(Optional.of(sampleHerb));
        when(herbMapper.toResponse(sampleHerb)).thenReturn(sampleResponse);

        HerbResponse result = herbService.getHerbById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Nghệ vàng");
        assertThat(result.getScientificName()).isEqualTo("Curcuma longa");
    }

    @Test
    @DisplayName("getHerbById - Throw exception khi không tìm thấy")
    void getHerbById_WhenNotFound_ShouldThrowException() {
        when(herbRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> herbService.getHerbById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("searchHerbs - Trả về kết quả tìm kiếm")
    void searchHerbs_ShouldReturnMatchingHerbs() {
        when(herbRepository.searchByKeyword("nghệ")).thenReturn(List.of(sampleHerb));
        when(herbMapper.toResponse(sampleHerb)).thenReturn(sampleResponse);

        List<HerbResponse> results = herbService.searchHerbs("nghệ");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Nghệ vàng");
    }

    @Test
    @DisplayName("createHerb - Tạo herb mới thành công")
    void createHerb_ShouldCreateAndReturnHerb() {
        when(herbMapper.toEntity(any(HerbRequest.class))).thenReturn(sampleHerb);
        when(herbRepository.save(any(Herb.class))).thenReturn(sampleHerb);
        when(herbMapper.toResponse(sampleHerb)).thenReturn(sampleResponse);

        HerbResponse result = herbService.createHerb(sampleRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Nghệ vàng");
        verify(herbRepository).save(any(Herb.class));
    }

    @Test
    @DisplayName("updateHerb - Cập nhật herb thành công")
    void updateHerb_WhenFound_ShouldUpdateAndReturn() {
        when(herbRepository.findById(1L)).thenReturn(Optional.of(sampleHerb));
        when(herbRepository.save(any(Herb.class))).thenReturn(sampleHerb);
        when(herbMapper.toResponse(sampleHerb)).thenReturn(sampleResponse);

        HerbResponse result = herbService.updateHerb(1L, sampleRequest);

        assertThat(result).isNotNull();
        verify(herbMapper).updateEntity(sampleHerb, sampleRequest);
        verify(herbRepository).save(sampleHerb);
    }

    @Test
    @DisplayName("deleteHerb - Xóa herb thành công")
    void deleteHerb_WhenFound_ShouldDelete() {
        when(herbRepository.findById(1L)).thenReturn(Optional.of(sampleHerb));

        herbService.deleteHerb(1L);

        verify(herbEmbeddingRepository).deleteByHerbId(1L);
        verify(herbRepository).delete(sampleHerb);
    }

    @Test
    @DisplayName("deleteHerb - Throw exception khi không tìm thấy")
    void deleteHerb_WhenNotFound_ShouldThrowException() {
        when(herbRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> herbService.deleteHerb(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
