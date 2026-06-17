package kny.noomnu.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor  // 1. 프론트엔드와 통신할 때 (@RequestBody) 필요한 기본 생성자
@AllArgsConstructor // 2. DataInitializer에서 new CardCreateRequest(A, B, C)를 쓰기 위한 전체 인자 생성자
public class CardCreateRequest {

    private String frontContent; // 카드의 앞면 (질문 텍스트 또는 이미지 Base64 데이터)
    private String backContent;  // 카드의 뒷면 (AI 답변 또는 이미지 분석 결과)
    private Long userId;         // 카드를 생성한 유저의 식별 ID (현재 가짜 유저 '1')
    private boolean isDefault;
}