package kny.noomnu.component;

import kny.noomnu.domain.Card;
import kny.noomnu.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CardRepository cardRepository;

    @Override
    public void run(String... args) throws Exception {
        log.info("==== 🚀 서버 구동 시점 데이터 초기화 시작 ====");

        // 🌟 userId 0L을 시스템 공용 추천 카드 데이터의 주인으로 지정합니다.
        Long systemUserId = 0L;

        // 시스템 공용 카드가 이미 생성되어 있는지 확인
        if (cardRepository.findByUserId(systemUserId).isEmpty()) {
            log.info("✅ 시스템 공용 추천 카드 20종 생성 시작...");

            // 20종의 데이터 예시 (실제 서비스하시는 아이콘 정보로 채워주세요)
            String[][] defaultIcons = {
                {"📶 와이파이", "무선 인터넷 연결 상태를 확인합니다."},
                {"🔋 배터리", "남은 전력량을 확인합니다."},
                {"⚙️ 설정", "폰의 전반적인 환경을 제어합니다."},
                {"📷 카메라", "사진이나 동영상을 촬영합니다."},
                {"📞 전화", "음성 통화를 실행합니다."},
                {"💬 메시지", "문자 메시지를 주고받습니다."},
                {"🌐 브라우저", "인터넷 웹 서핑을 즐깁니다."},
                {"📧 이메일", "전자 우편을 관리합니다."},
                {"📍 위치", "현재 위치를 확인하거나 GPS를 설정합니다."},
                {"🎵 음악", "저장된 음악을 재생합니다."},
                {"🖼️ 갤러리", "찍은 사진과 영상을 확인합니다."},
                {"🗓️ 캘린더", "일정을 등록하고 관리합니다."},
                {"⏰ 알람", "특정 시간에 알람을 설정합니다."},
                {"🛒 스토어", "앱이나 게임을 다운로드합니다."},
                {"📂 파일", "폰에 저장된 문서를 관리합니다."},
                {"💬 카카오톡", "메신저로 대화를 나눕니다."},
                {"📺 유튜브", "동영상을 시청합니다."},
                {"🗺️ 지도", "길을 찾거나 지도를 확인합니다."},
                {"💸 결제", "모바일로 간편하게 결제합니다."},
                {"👤 연락처", "전화번호부를 관리합니다."}                  
            };

            for (String[] icon : defaultIcons) {
                Card card = Card.builder()
                        .frontContent(icon[0])
                        .backContent(icon[1])
                        .userId(systemUserId) // 0번 유저에게 할당
                        .isDefault(true)      // 🌟 공용 데이터임을 명시
                        .build();
                cardRepository.save(card);
            }
            log.info("🎉 20종 추천 카드 배포 완료!");
        } else {
            log.info("ℹ️ 시스템 공용 카드가 이미 존재하므로 초기화를 건너뜁니다.");
        }

        log.info("==== 🏁 데이터 초기화 프로세스 종료 ====");
    }
}