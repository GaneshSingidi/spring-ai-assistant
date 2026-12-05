package com.example.springaihello.controller;

import com.example.springaihello.dto.GroundedAnswer;
import com.example.springaihello.dto.IngestRequest;
import com.example.springaihello.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/kb")
public class KnowledgeController {

    private final KnowledgeBaseService kbService;

    public KnowledgeController(KnowledgeBaseService kbService) {
        this.kbService = kbService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingest(@Valid @RequestBody IngestRequest request) {
        int chunksStored = kbService.ingestDocument(request);
        return ResponseEntity.ok(Map.of(
                "status", "Ingested successfully",
                "title", request.title(),
                "chunksStored", chunksStored
        ));
    }

    @GetMapping("/ask")
    public ResponseEntity<GroundedAnswer> ask(@RequestParam String question) {
        return ResponseEntity.ok(kbService.askKnowledgeBase(question));
    }
}
