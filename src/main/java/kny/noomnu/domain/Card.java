package kny.noomnu.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "cards")
@Getter
@NoArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT", name = "front_content")
    private String frontContent; 

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT", name = "back_content")
    private String backContent;  

    @Column(nullable = false, name = "user_id")
    private Long userId;         

    // 🟢 [수정] 기본 제공 카드 여부 필드 추가
    @Column(name = "is_default")
    private Boolean isDefault=false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 🌟 [수정] 빌더가 모든 필드를 포함하도록 생성자 수정
    @Builder
public Card(String frontContent, String backContent, Long userId, Boolean isDefault) {
    this.frontContent = frontContent;
    this.backContent = backContent;
    this.userId = userId;
    this.isDefault = (isDefault != null) ? isDefault : false; // 👈 null이면 false로 처리
    this.createdAt = LocalDateTime.now();
}
}