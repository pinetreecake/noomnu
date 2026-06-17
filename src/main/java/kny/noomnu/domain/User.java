package kny.noomnu.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "users") // MySQL에서 'user'는 예약어일 수 있으므로 테이블명을 'users'로 지정합니다.
@Getter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL의 Auto_Increment 방식을 사용합니다.
    private Long id;

    @Column(nullable = false, unique = true) // 아이디는 중복될 수 없습니다.
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Builder
    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }
}
