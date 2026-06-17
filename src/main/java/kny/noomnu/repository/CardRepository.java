package kny.noomnu.repository;

import kny.noomnu.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {
    
    // 🟢 [핵심] 이 메서드 선언을 추가해야 CardService에서 빨간 줄이 사라집니다.
    List<Card> findByUserId(Long userId);
    
    // (참고) 나중에 isDefault 필드를 추가한 뒤에는 아래 메서드들도 여기에 추가하세요
    List<Card> findByUserIdAndIsDefaultFalse(Long userId);
    List<Card> findByIsDefaultTrue();
}


