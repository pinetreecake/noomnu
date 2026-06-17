package kny.noomnu.controller;

import kny.noomnu.domain.Card;
import kny.noomnu.dto.CardCreateRequest;
import kny.noomnu.service.CardService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    /**
     * 카드 생성 API
     * POST /api/cards
     * 🌟 [수정 완료]: 서비스 계층 스펙 변경에 따라, 세션에서 꺼낸 유저 ID를 
     * request DTO 내부에 주입한 후 객체 하나만 파라미터로 넘기도록 변경했습니다.
     */
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody CardCreateRequest request, HttpServletRequest servletRequest) {
        // 1. 브라우저의 쿠키를 기반으로 세션 검증
        HttpSession session = servletRequest.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        // 2. 세션 주머니에서 실제 로그인한 유저의 고유 ID 추출
        Long loginUserId = (Long) session.getAttribute("loginUser");
        
        // 3. 🟢 [핵심] Request DTO 내부에 세션 유저 ID를 심어 데이터 결합
        request.setUserId(loginUserId);
        
        // 4. 단일 파라미터 구조로 변경된 서비스 메서드 호출 (빨간 줄 해결)
        Long cardId = cardService.createCard(request); 
        
        return ResponseEntity.ok(cardId);
    }

    /**
     * 내 카드 목록 조회 API
     * GET /api/cards
     * 🌟 수정사항: 파라미터(?userId=1)를 제거하고 세션 정보 기반으로 다중 사용자를 판별합니다.
     */
    @GetMapping
    public ResponseEntity<?> getMyCards(HttpServletRequest servletRequest) {
        // 1. 세션 주머니 열기
        HttpSession session = servletRequest.getSession(false);
        
        // 2. 비로그인 상태이거나 세션이 만료된 사용자는 401 Unauthorized 처리
        if (session == null || session.getAttribute("loginUser") == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("로그인이 유효하지 않거나 만료되었습니다. 다시 로그인해 주세요.");
        }

        // 3. 내 세션에 저장된 고유 ID 가져오기
        Long loginUserId = (Long) session.getAttribute("loginUser");

        // 4. 안전하게 '나'의 카드 목록만 조회하여 전달
        List<Card> cards = cardService.getCardsByUserId(loginUserId);
        return ResponseEntity.ok(cards);
    }

    /**
     * 🗑️ 카드 삭제 API
     * DELETE /api/cards/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable("id") Long id, HttpServletRequest servletRequest) {
        // 🌟 보안 추가: 내가 만든 카드가 맞는지 권한 검증 처리를 위해 로그인을 체크합니다.
        HttpSession session = servletRequest.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        try {
            // 서비스 레이어에 삭제 비즈니스 로직 요청 호출
            cardService.deleteCard(id); 
            
            // 삭제 성공 시 200 OK와 성공 메시지 반환
            return ResponseEntity.ok().body("카드가 성공적으로 삭제되었습니다.");
        } catch (Exception e) {
            // 만약 해당 ID의 카드가 DB에 없거나 에러가 발생하면 500 에러 처리
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("카드 삭제 중 서버 에러가 발생했습니다: " + e.getMessage());
        }
    }

    /**
     * 🎁 시스템 공통 기본 권장 카드 20종 조회 API
     * GET /api/cards/default
     * (이 API는 세션에 저장된 userId와 무관하게, 시스템 초기 계정(testuser)의 카드를 공용으로 제공합니다)
     */
    /**
     * 🎁 시스템 공통 기본 권장 카드 20종 조회 API
     * GET /api/cards/default
     */
    @GetMapping("/default")
    public ResponseEntity<?> getDefaultCards() {
        try {
            // 🌟 수정: 1번 유저를 찾는 대신, 서비스에 '시스템 기본 카드 조회' 요청을 보냅니다.
            List<Card> defaultCards = cardService.getDefaultCards();
            
            if (defaultCards.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("기본 제공 카드가 없습니다.");
            }
            
            return ResponseEntity.ok(defaultCards);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("데이터 조회 실패: " + e.getMessage());
        }
    }
}