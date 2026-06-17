package kny.noomnu.controller;

import kny.noomnu.domain.User;
import kny.noomnu.dto.UserDto;
import kny.noomnu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 회원가입 API
     * POST /api/users/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody UserDto.SignUpRequest request) {
        try {
            Long userId = userService.signUp(request);
            return ResponseEntity.ok("회원가입 성공! 가입 ID: " + userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 로그인 API
     * POST /api/users/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserDto.LoginRequest request, HttpServletRequest servletRequest) {
        try {
            User loginUser = userService.login(request);

            // 로그인 성공 시 세션 생성 및 회원 정보 저장
            HttpSession session = servletRequest.getSession();
            session.setAttribute("loginUser", loginUser.getId()); // 세션에 고유 ID 저장

            return ResponseEntity.ok("로그인에 성공했습니다. 환영합니다, " + loginUser.getName() + "님!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    /**
     * 현재 브라우저의 세션이 살아있는지 체크하는 API
     * GET /api/users/login-check
     */
    @GetMapping("/login-check")
    public ResponseEntity<?> loginCheck(HttpServletRequest servletRequest) {
        // 기존 세션이 없다면 새로 생성하지 않고 null을 반환하도록 설정합니다.
        HttpSession session = servletRequest.getSession(false);
        
        // 세션이 없거나 세션에 저장된 유저 식별자 정보가 없다면 401(Unauthorized) 에러 반환
        if (session == null || session.getAttribute("loginUser") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        
        return ResponseEntity.ok("인증된 사용자입니다.");
    }

    /**
     * 로그아웃 API
     * POST /api/users/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate(); // 세션 무효화
        }
        return ResponseEntity.ok("로그아웃 되었습니다.");
    }
}