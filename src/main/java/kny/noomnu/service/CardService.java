package kny.noomnu.service;

import kny.noomnu.domain.Card;
import kny.noomnu.dto.CardCreateRequest;
import kny.noomnu.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;

    /**
     * 챗봇 대화 결과를 바탕으로 단어 카드 저장
     */
    @Transactional
    public Long createCard(CardCreateRequest request) {
        Card card = Card.builder()
                .frontContent(request.getFrontContent())
                .backContent(request.getBackContent())
                .userId(request.getUserId())
                .build();

        return cardRepository.save(card).getId();
    }

    /**
     * 특정 사용자의 단어 카드 목록 조회
     */
    public List<Card> getCardsByUserId(Long userId) {
        return cardRepository.findByUserIdAndIsDefaultFalse(userId);
    }

    /**
     * 🟢 [빨간 줄 해결] 시스템 기본 20종 카드를 조회하는 메서드
     * testuser(기본 ID: 1L)가 가진 카드들을 시스템 공용 카드로 간주하여 반환합니다.
     */
    public List<Card> getDefaultCards() {
        return cardRepository.findByUserId(0L); 
    }

    /**
     * 🗑️ 특정 단어 카드 삭제
     */
    @Transactional
    public void deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new IllegalArgumentException("해당 카드가 존재하지 않습니다. ID: " + cardId);
        }
        cardRepository.deleteById(cardId);
    }
}