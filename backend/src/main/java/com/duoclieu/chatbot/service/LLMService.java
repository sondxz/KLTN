package com.duoclieu.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
public class LLMService {

    private static final Logger log = LoggerFactory.getLogger(LLMService.class);
    private final WebClient webClient;

    @Value("${app.cloudflare.api-key:123456}")
    private String cloudflareApiKey;

    @Value("${app.cloudflare.url:https://restless-poetry-0bc8.hoangsonnguyen204.workers.dev/embed}")
    private String cloudflareBaseUrl;

    public LLMService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String generateResponse(String prompt) {
        try {
            // Chuyển URL từ /embed sang /chat
            String chatUrl = cloudflareBaseUrl.replace("/embed", "/chat");
            
            Map<String, Object> requestBody = Map.of("prompt", prompt);

            JsonNode response = webClient.post()
                .uri(chatUrl)
                .header("Authorization", "Bearer " + cloudflareApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

            if (response != null && response.has("response")) {
                return response.get("response").asText();
            }
            return "Xin lỗi, tôi không thể xử lý câu hỏi lúc này.";
        } catch (Exception e) {
            log.error("Cloudflare LLM Error: {}", e.getMessage());
            return "Xin lỗi, đã có lỗi xảy ra khi kết nối với Cloudflare AI.";
        }
    }

    public String buildRAGPrompt(String userQuestion, String context) {
        return """
                Bạn là một chuyên gia về dược liệu và y học cổ truyền. Hãy trả lời câu hỏi của người dùng một cách thân thiện, chính xác và dễ hiểu dựa trên dữ liệu được cung cấp dưới đây.

                HƯỚNG DẪN TRẢ LỜI:
                1. Nếu dữ liệu có tên cây dược liệu khớp với câu hỏi:
                   - Trả lời tổng quát về đặc điểm, công dụng, cách dùng và lưu ý.
                   - Nếu người dùng hỏi một thông tin cụ thể (như tên khoa học hay liều dùng), hãy trả lời tập trung vào thông tin đó trước.
                2. Nếu dữ liệu không liên quan đến câu hỏi: 
                   - Hãy lịch sự thông báo rằng hiện tại dữ liệu của bạn chưa có thông tin về vấn đề này.
                3. VĂN PHONG & CHÍNH TẢ: 
                   - Bạn PHẢI sử dụng tiếng Việt chuẩn, không viết sai chính tả, không dùng từ ngữ địa phương.
                   - Trình bày mạch lạc bằng các đoạn văn hoặc gạch đầu dòng.
                   - Tuyệt đối không thêm bất kỳ ký tự nào (như C:, -, 1.) ở phía trước đường link.
                   - NGUỒN THAM KHẢO: Nếu có link, hãy in chính xác theo định dạng: [Xem chi tiết tại đây](URL) ở một dòng riêng biệt cuối cùng.

                DỮ LIỆU DƯỢC LIỆU:
                %s

                CÂU HỎI CỦA NGƯỜI DÙNG:
                %s

                Câu trả lời của bạn:
                """.formatted(context, userQuestion);
    }
}
