package com.example.springaihello.controller;

import com.example.springaihello.dto.AskRequest;
import com.example.springaihello.dto.AskResponse;
import com.example.springaihello.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiAssistantService aiService;

    public AiController(AiAssistantService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<AskResponse> ask(@Valid @RequestBody AskRequest request) {
        AskResponse response = aiService.generateAnswer(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/history")
    public ResponseEntity<List<AskResponse>> getHistory(@RequestParam(required = false) String topic) {
        return ResponseEntity.ok(aiService.getHistory(topic));
    }

}
