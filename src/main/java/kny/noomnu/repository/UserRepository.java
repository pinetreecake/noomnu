package kny.noomnu.repository;

import kny.noomnu.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // 로그인 시 입력받은 아이디(username)로 회원 정보를 찾기 위한 메서드
    Optional<User> findByUsername(String username);
}
