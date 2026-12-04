package com.example.springaihello.service;

import com.example.springaihello.dto.AskRequest;
import com.example.springaihello.dto.AskResponse;
import com.example.springaihello.entity.ChatHistory;
import com.example.springaihello.repository.ChatHistoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final ChatHistoryRepository repository;

    public AiAssistantService(ChatClient.Builder builder, ChatHistoryRepository repository) {
        this.chatClient = builder.build();
        this.repository = repository;
    }

    @Transactional
    public AskResponse generateAnswer(AskRequest request) {
        String effectiveTopic = (request.topic() == null || request.topic().isBlank())
                ? "General"
                : request.topic().trim();

        String aiReply = chatClient.prompt()
                .system("You are a concise senior Java architect. Answer strictly in 2-3 clear sentences.")
                .user("Topic: " + effectiveTopic + "\nQuestion: " + request.prompt())
                .call()
                .content();

        ChatHistory saved = repository.save(
                new ChatHistory(effectiveTopic, request.prompt(), aiReply, Instant.now())
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AskResponse> getHistory(String topic) {
        List<ChatHistory> records = (topic == null || topic.isBlank())
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByTopicIgnoreCaseOrderByCreatedAtDesc(topic.trim());

        return records.stream()
                .map(this::toResponse)
                .toList();
    }

    private AskResponse toResponse(ChatHistory entity) {
        return new AskResponse(
                entity.getId(),
                entity.getTopic(),
                entity.getQuestion(),
                entity.getAnswer(),
                entity.getCreatedAt()
        );
    }
}
