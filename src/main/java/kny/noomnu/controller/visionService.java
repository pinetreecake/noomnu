package kny.noomnu.controller;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.imgscalr.Scalr;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class visionService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String analyzeIcon(MultipartFile image, String question) {

        String url = "http://localhost:11434/api/generate";

        try {

            BufferedImage original = ImageIO.read(image.getInputStream());
            BufferedImage resized = Scalr.resize(original, 1024);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(resized, "png", baos);

            String base64Image = Base64.getEncoder()
                    .encodeToString(baos.toByteArray());

            String prompt = """
                    당신은 이미지 분석 전문가입니다.

                    반드시 JSON만 반환하세요.
                    다른 설명, 이모지, 코드블록 금지.

                    형식:
                    {
                      "summary": "",
                      "iconMeaning": "",
                      "confidence": ""
                    }

                    사용자 질문:
                    %s
                    """.formatted(question);

            Map<String, Object> body = Map.of(
                    "model", "qwen2.5vl",
                    "prompt", prompt,
                    "stream", false,
                    "images", new String[]{base64Image},
                    "options", Map.of(
                            "temperature", 0.1,
                            "top_p", 0.9
                    )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

            String responseBody = response.getBody();

            if (responseBody == null || responseBody.isBlank()) {
                return "이미지 분석 결과가 없습니다.";
            }

            JsonNode root = objectMapper.readTree(responseBody);
            String aiResponse = root.path("response").asText();

            // 🔥 핵심: JSON만 추출 + 정리
            String cleanJson = extractJson(aiResponse);

            JsonNode resultNode = objectMapper.readTree(cleanJson);

            String summary = resultNode.path("summary").asText();
            String iconMeaning = resultNode.path("iconMeaning").asText();
            String confidence = resultNode.path("confidence").asText();

            return """
                    📊 분석 결과

                    📌 설명: %s
                    💡 의미: %s
                    🎯 신뢰도: %s
                    """.formatted(summary, iconMeaning, confidence);

        } catch (Exception e) {
            e.printStackTrace();
            return "이미지 분석 실패 : " + e.getMessage();
        }
    }

    /**
     * 🔥 JSON만 안전하게 추출
     */
    private String extractJson(String text) {

        if (text == null) return "{}";

        // 1. ```json 제거
        text = text.replaceAll("```json", "");
        text = text.replaceAll("```", "");

        // 2. 앞뒤 공백 제거
        text = text.trim();

        // 3. JSON 블록만 추출
        Pattern pattern = Pattern.compile("\\{.*\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group();
        }

        return "{}";
    }
}