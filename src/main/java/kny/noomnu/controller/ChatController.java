package kny.noomnu.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kny.noomnu.dto.QuestionRequest;
import kny.noomnu.service.LlamaService;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final LlamaService llamaService;

    public ChatController(LlamaService llamaService) {
        this.llamaService = llamaService;
    }

    @PostMapping("/ask")
    public String ask(@RequestBody QuestionRequest request) {
        return llamaService.ask(request.getQuestion());
    }

    
}



