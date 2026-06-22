// package kny.noomnu.service;

// import kny.noomnu.domain.User;
// import kny.noomnu.dto.CardCreateRequest;
// import kny.noomnu.dto.UserDto;
// import kny.noomnu.repository.UserRepository;
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// @Service
// @RequiredArgsConstructor
// @Transactional(readOnly = true)
// public class UserService {

//     private final UserRepository userRepository;
//     private final CardService cardService; // 🌟 자동 카드 발급을 위해 의존성을 주입합니다.

//     /**
//      * 회원가입 로직
//      */
//     @Transactional
//     public Long signUp(UserDto.SignUpRequest dto) {
//         // 1. 중복 가입 검증 등 기존 로직 수행
//         if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
//             throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
//         }

//         // 2. 신규 유저 엔티티 빌드 및 DB 저장
//         User user = User.builder()
//                 .username(dto.getUsername())
//                 .password(dto.getPassword()) // 실제 서비스 시 암호화 필요
//                 .name(dto.getName())
//                 .build();

//         User savedUser = userRepository.save(user);
//         Long newUserId = savedUser.getId();

//         // 🌟 3. 가입 성공 즉시 이 유저(newUserId)에게 20종 추천 카드 자동 부여
//         initDefaultCardsForNewUser(newUserId);

//         return newUserId;
//     }

//     /**
//      * 🟢 [빨간 줄 해결 핵심] 로그인 기능 복구
//      * UserController의 세션 연동과 완벽하게 정렬되도록 복원했습니다.
//      * 성공 시 회원 객체(User)를 반환하고, 실패 시 예외를 던집니다.
//      */
//     public User login(UserDto.LoginRequest request) {
//         // 1. 아이디 존재 여부 확인
//         User user = userRepository.findByUsername(request.getUsername())
//                 .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 아이디입니다."));

//         // 2. 비밀번호 일치 여부 확인
//         if (!user.getPassword().equals(request.getPassword())) {
//             throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
//         }

//         return user;
//     }

//     /**
//      * 🎁 신규 가입자 전용 스마트폰 필수 아이콘 20종 자동 발급 헬퍼 메서드
//      */
//     private void initDefaultCardsForNewUser(Long userId) {
//         // [A. 연결 및 통신 제어 6종]
//         saveHelper("📶 와이파이 (Wi-Fi)", "선 없이 무선 인터넷을 연결해 주는 신호입니다. 안테나 눈금이 많을수록 인터넷이 잘 터집니다.", userId);
//         saveHelper("🔷 블루투스 (Bluetooth)", "무선 이어폰, 스피커 등을 스마트폰과 선 없이 가까운 거리에서 직접 연결해 주는 기술입니다.", userId);
//         saveHelper("✈️ 비행기 탑승 모드", "비행기 안에서 전파 방해를 막기 위해 통신, 데이터, 와이파이 신호를 한 번에 차단하는 기능입니다.", userId);
//         saveHelper("🔗 모바일 핫스팟", "내 스마트폰 데이터를 주변 친구나 노트북이 무선으로 나누어 쓸 수 있도록 공유기를 켜주는 기능입니다.", userId);
//         saveHelper("📶 모바일 데이터", "와이파이가 없는 야외에서 인터넷, 카카오톡, 유튜브 등을 이용할 수 있게 해주는 통신사 유료 데이터 신호입니다.", userId);
//         saveHelper("🔄 데이터 동기화", "내 스마트폰의 사진이나 연락처를 인터넷 세상의 안전한 보관함(클라우드)에 똑같이 맞춰 백업하는 기능입니다.", userId);

//         // [B. 화면 및 편의 기능 7종]
//         saveHelper("📍 위치 서비스 (GPS)", "지도나 배달 앱을 쓸 때, 스마트폰이 인공위성 신호를 받아 내 현재 위치를 정확히 찾아내는 기능입니다.", userId);
//         saveHelper("🔦 손전등 (플래시)", "어두운 곳에서 스마트폰 카메라 옆의 전등을 불빛처럼 환하게 켜주는 기능입니다.", userId);
//         saveHelper("🔄 화면 회전 잠금", "누워서 폰을 볼 때 화면이 제멋대로 가로로 돌아가지 않도록 세로 방향으로 고정하는 기능입니다.", userId);
//         saveHelper("🌙 다크 모드", "흰색 바탕 화면을 검은색으로 바꾸어 눈의 피로를 줄이고 배터리를 아껴주는 야간 모드 기능입니다.", userId);
//         saveHelper("🔲 QR 코드 스캔", "사각형 모양의 무늬 바코드로, 카메라로 비추면 특정 웹사이트나 결제 창으로 즉시 이동합니다.", userId);
//         saveHelper("💳 NFC (근거리통신)", "스마트폰을 카드 결제기나 버스 단말기에 대기만 해도 삼성페이나 교통카드 결제가 작동하게 돕는 기능입니다.", userId);
//         saveHelper("📸 화면 캡처", "지금 내 스마트폰 화면에 보이는 모습을 그대로 사진 찍어 사진첩(갤러리)에 보관해 주는 기능입니다.", userId);

//         // [C. 소리 및 알림 제어 4종]
//         saveHelper("📳 진동 모드", "벨소리를 끄고 스마트폰이 르르릉 떨리는 소리로 전화나 메시지가 왔음을 조용히 알려주는 기능입니다.", userId);
//         saveHelper("🔇 무음 모드", "벨소리와 진동을 모두 끄고 오직 불빛만으로 알림을 확인하도록 만드는 조용한 상태입니다.", userId);
//         saveHelper("🚫 방해금지 모드", "잠을 자거나 회의할 때 전화, 문자, 알림 소리가 울리지 않도록 차단해 주는 기능입니다.", userId);
//         saveHelper("👁️ 편안하게 보기", "화면의 푸른 빛을 차단하고 노스름하게 바꿔 밤에 스마트폰을 볼 때 시력을 보호하고 숙면을 돕는 기능입니다.", userId);

//         // [D. 시스템 및 저장공간 3종]
//         saveHelper("🔋 절전 모드", "배터리가 부족할 때, 화면 밝기와 성능을 자동으로 낮추어 전력을 최대한 아껴주는 고마운 기능입니다.", userId);
//         saveHelper("⚙️ 설정 / 시스템", "스마트폰의 비밀번호 변경, 글자 크기 조정 등 내 스마트폰의 모든 환경을 바꾸는 종합 제어실입니다.", userId);
//         saveHelper("🔄 새로고침", "인터넷 창이나 앱 화면의 정보를 최신 상태로 다시 불러와 변경된 내용을 갱신해 주는 기능입니다.", userId);
//     }

//     // UserService.java 수정
//     private void saveHelper(String front, String back, Long userId) {
//     CardCreateRequest request = new CardCreateRequest();
//     request.setFrontContent(front);
//     request.setBackContent(back);
//     request.setUserId(userId);
//     request.isDefault(); // 🌟 여기가 핵심입니다!
//     cardService.createCard(request);
// }
// }

package kny.noomnu.service;

import kny.noomnu.domain.User;
import kny.noomnu.dto.UserDto;
import kny.noomnu.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 가입 및 로그인 인증을 담당하는 서비스입니다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    /**
     * 회원가입 로직: 중복 확인 후 사용자를 저장합니다.
     */
    @Transactional
    public Long signUp(UserDto.SignUpRequest dto) {
        // 1. 중복 가입 검증
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }

        // 2. 신규 유저 엔티티 빌드 및 DB 저장
        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword()) 
                .name(dto.getName())
                .build();

        return userRepository.save(user).getId();
    }

    /**
     * 로그인 로직: 아이디 확인 및 비밀번호를 검증합니다.
     */
    public User login(UserDto.LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 아이디입니다."));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        return user;
    }
}