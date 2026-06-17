package kny.noomnu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * 사용자가 대문 주소(/)로 접속하면 로그인 페이지(login.html)를 바로 보여줍니다.
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/login.html";
    }

    /**
     * 채팅 화면 주소 매핑
     */
    @GetMapping("/chat")
    public String chatPage() {
        return "redirect:/chat.html";
    }
}
