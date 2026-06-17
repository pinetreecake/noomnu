package kny.noomnu.dto;

import lombok.Getter;
import lombok.Setter;

public class UserDto {

    // 회원가입 요청 양식
    @Getter @Setter
    public static class SignUpRequest {
        private String username;
        private String password;
        private String name;
    }

    // 로그인 요청 양식
    @Getter @Setter
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
