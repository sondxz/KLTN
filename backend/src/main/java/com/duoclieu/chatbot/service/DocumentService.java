package com.duoclieu.chatbot.service;

import com.duoclieu.chatbot.dto.response.DocumentUploadResponse;
import com.duoclieu.chatbot.entity.DocumentUpload;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.exception.ResourceNotFoundException;
import com.duoclieu.chatbot.repository.DocumentEmbeddingRepository;
import com.duoclieu.chatbot.repository.DocumentUploadRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service xử lý upload, trích xuất text và tạo embedding cho tài liệu PDF/DOCX
 */
@Service
@SuppressWarnings("null")
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024; // 10MB
    private static final int CHUNK_SIZE = 500;
    private static final List<String> ALLOWED_TYPES = List.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final DocumentUploadRepository documentUploadRepository;
    private final DocumentEmbeddingRepository documentEmbeddingRepository;
    private final UserRepository userRepository;
    private final EmbeddingService embeddingService;

    public DocumentService(DocumentUploadRepository documentUploadRepository,
                           DocumentEmbeddingRepository documentEmbeddingRepository,
                           UserRepository userRepository,
                           EmbeddingService embeddingService) {
        this.documentUploadRepository = documentUploadRepository;
        this.documentEmbeddingRepository = documentEmbeddingRepository;
        this.userRepository = userRepository;
        this.embeddingService = embeddingService;
    }

    /**
     * Upload và xử lý tài liệu:
     * 1. Kiểm tra file hợp lệ
     * 2. Trích xuất text
     * 3. Lưu metadata
     * 4. Tạo embedding cho từng chunk
     */
    public DocumentUploadResponse uploadDocument(MultipartFile file, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Validate file
        validateFile(file);

        String originalName = file.getOriginalFilename();
        String fileType = detectFileType(file);

        // Lưu metadata PROCESSING (transaction riêng)
        DocumentUpload doc = saveNewDocument(user, originalName, fileType, file.getSize());

        try {
            // Trích xuất text (ngoài transaction)
            String text = extractText(file, fileType);
            if (text == null || text.isBlank()) {
                saveFailedDocument(doc);
                throw new IllegalArgumentException("Không thể đọc nội dung từ file. File có thể bị mã hóa hoặc chỉ chứa hình ảnh.");
            }

            // Chia thành chunks và tạo embedding (Gemini API calls - ngoài DB transaction)
            List<String> chunks = splitIntoChunks(text, CHUNK_SIZE);
            int savedChunks = 0;

            for (int i = 0; i < chunks.size(); i++) {
                float[] embedding = embeddingService.createEmbedding(chunks.get(i));
                if (embedding.length > 0) {
                    String vectorString = VectorSearchService.floatArrayToVectorString(embedding);
                    // Mỗi chunk save là transaction ngắn riêng biệt
                    saveEmbeddingChunk(doc.getId(), chunks.get(i), vectorString, i);
                    savedChunks++;
                }
            }

            // Cập nhật trạng thái READY (transaction riêng)
            doc = saveDocumentStatus(doc, savedChunks);

            log.info("Document '{}' processed: {} chunks embedded for user '{}'", originalName, savedChunks, username);

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error processing document '{}': {}", originalName, e.getMessage());
            saveFailedDocument(doc);
            throw new RuntimeException("Lỗi xử lý tài liệu: " + e.getMessage(), e);
        }

        return toResponse(doc);
    }

    @Transactional
    public DocumentUpload saveNewDocument(User user, String fileName, String fileType, long fileSize) {
        DocumentUpload doc = DocumentUpload.builder()
                .user(user)
                .fileName(fileName)
                .fileType(fileType)
                .fileSize(fileSize)
                .status("PROCESSING")
                .build();
        return Objects.requireNonNull(documentUploadRepository.save(doc));
    }

    @Transactional
    public void saveEmbeddingChunk(Long docId, String chunkText, String vectorString, int chunkIndex) {
        documentEmbeddingRepository.saveWithEmbedding(
                docId, chunkText, vectorString, "@cf/baai/bge-m3", chunkIndex);
    }

    @Transactional
    public void saveFailedDocument(DocumentUpload doc) {
        doc.setStatus("FAILED");
        documentUploadRepository.save(doc);
    }

    /**
     * Cập nhật trạng thái và số chunk sau khi xử lý xong
     */
    @Transactional
    public DocumentUpload saveDocumentStatus(DocumentUpload doc, int savedChunks) {
        doc.setChunkCount(savedChunks);
        doc.setStatus(savedChunks > 0 ? "READY" : "FAILED");
        return documentUploadRepository.save(doc);
    }

    /**
     * Lấy danh sách tài liệu của user
     */
    public List<DocumentUploadResponse> getDocuments(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        return documentUploadRepository.findActiveByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Xóa mềm tài liệu và embeddings liên quan
     */
    @Transactional
    public void deleteDocument(Long documentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        DocumentUpload doc = documentUploadRepository.findByIdAndUserId(documentId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        doc.setDeletedAt(LocalDateTime.now());
        documentUploadRepository.save(doc);
        log.info("Soft-deleted document {} for user '{}'", documentId, username);
    }

    // ---- private helpers ----

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File không được để trống.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File vượt quá giới hạn 10MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Chỉ chấp nhận file PDF hoặc DOCX.");
        }
    }

    private String detectFileType(MultipartFile file) {
        String ct = file.getContentType();
        if ("application/pdf".equals(ct)) return "PDF";
        return "DOCX";
    }

    private String extractText(MultipartFile file, String fileType) throws IOException {
        if ("PDF".equals(fileType)) {
            return extractFromPdf(file);
        } else {
            return extractFromDocx(file);
        }
    }

    private String extractFromPdf(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        try (PDDocument pdfDoc = Loader.loadPDF(bytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(pdfDoc);
        }
    }

    private String extractFromDocx(MultipartFile file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream())) {
            StringBuilder sb = new StringBuilder();
            doc.getParagraphs().forEach(p -> {
                String text = p.getText();
                if (text != null && !text.isBlank()) {
                    sb.append(text).append("\n");
                }
            });
            return sb.toString();
        }
    }

    private List<String> splitIntoChunks(String text, int maxChunkSize) {
        if (text.length() <= maxChunkSize) {
            return List.of(text);
        }
        List<String> chunks = new ArrayList<>();
        String[] sentences = text.split("(?<=[.!?\\n])\\s*");
        StringBuilder current = new StringBuilder();
        for (String sentence : sentences) {
            if (current.length() + sentence.length() > maxChunkSize && current.length() > 0) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(sentence).append(" ");
        }
        if (current.length() > 0) {
            chunks.add(current.toString().trim());
        }
        return chunks;
    }

    private DocumentUploadResponse toResponse(DocumentUpload doc) {
        return DocumentUploadResponse.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .fileType(doc.getFileType())
                .fileSize(doc.getFileSize())
                .chunkCount(doc.getChunkCount())
                .status(doc.getStatus())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}
