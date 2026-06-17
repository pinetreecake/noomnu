package kny.noomnu.service;

import org.springframework.http.HttpHeaders;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class LlamaService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String ask(String question) {

        String url = "http://localhost:11434/api/generate";

        // ✔ 1. Prompt (한국어 + 3줄 제한)
        String prompt = """
        너는 한국어 디지털 기기 학습 도우미 챗봇이다.

        규칙:
        - 반드시 한국어로만 답변
        - 3문장 이하로 답변
        - 쉬운 단어 출력 권장
        - 핵심만 쉽게 설명
        - 이모지 사용 금지
        - 외래어 사용 금지
        - 쉬운 단어 사용 권장

        질문:
        %s
        """.formatted(question);

        // ✔ 2. Request body
        Map<String, Object> body = Map.of(
                "model", "llama3",
                "prompt", prompt,
                "stream", false
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

        try {
            // ✔ 3. Call API
            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

            String responseBody = response.getBody();

            System.out.println("RAW RESPONSE: " + responseBody);

            if (responseBody == null || responseBody.isBlank()) {
                return "응답이 비어 있습니다.";
            }
            
            // ✔ 4. JSON 파싱 (핵심)
            JsonNode root = objectMapper.readTree(responseBody);

            // ✔ 5. response만 추출 (JSON 제거 핵심)
            String result = root.path("response").asText();

            // ✔ 6. 자연 문장 정리
            result = result.replaceAll("\\.\\s*", ".\n");  // 문장 분리
            result = result.replaceAll("[\\p{So}\\p{Cn}]", ""); // 이모지 제거
            result = result.trim();

            return result;

        } catch (Exception e) {
            return "LLM 연결 실패: " + e.getMessage();
        }
    }
}