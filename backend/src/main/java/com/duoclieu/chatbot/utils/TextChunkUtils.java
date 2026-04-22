package com.duoclieu.chatbot.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class dùng chung cho việc chia văn bản thành các chunks nhỏ.
 * Dùng bởi EmbeddingService và DocumentService.
 */
public final class TextChunkUtils {

    private TextChunkUtils() {
    }

    /**
     * Chia text thành các chunks, cố gắng cắt tại ranh giới câu (.!?\n).
     * Nếu text ngắn hơn maxChunkSize, trả về list có 1 phần tử.
     *
     * @param text         văn bản gốc
     * @param maxChunkSize kích thước tối đa (ký tự) của mỗi chunk
     * @return list các chunk
     */
    public static List<String> splitIntoChunks(String text, int maxChunkSize) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        if (text.length() <= maxChunkSize) {
            return List.of(text.trim());
        }

        List<String> chunks = new ArrayList<>();
        // Ưu tiên cắt tại ranh giới câu để giữ ngữ nghĩa
        String[] sentences = text.split("(?<=[.!?\\n])\\s*");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            // Nếu câu đơn lẻ đã vượt limit → chia cứng theo ký tự
            if (sentence.length() > maxChunkSize) {
                if (!current.isEmpty()) {
                    chunks.add(current.toString().trim());
                    current = new StringBuilder();
                }
                for (int i = 0; i < sentence.length(); i += maxChunkSize) {
                    chunks.add(sentence.substring(i, Math.min(i + maxChunkSize, sentence.length())).trim());
                }
                continue;
            }

            if (current.length() + sentence.length() > maxChunkSize && !current.isEmpty()) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(sentence).append(" ");
        }

        if (!current.isEmpty()) {
            chunks.add(current.toString().trim());
        }

        return chunks;
    }
}
