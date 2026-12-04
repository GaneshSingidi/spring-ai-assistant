package com.example.springaihello.service;

import com.example.springaihello.dto.AskRequest;
import com.example.springaihello.dto.AskResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AiAssistantService{

    private final ChatClient chatClient;


    public AiAssistantService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }
    public AskResponse generateAnswer(AskRequest request){
    String effectiveTopic = (request.topic() == null || request.topic().isBlank())
            ? "General"
            : request.topic().trim();

    String aiReply = chatClient.prompt()
            .system("You are a concise senior Java architect. Answer strictly in 2-3 clear sentences.")
            .user("Topic: " + effectiveTopic + "\nQuestion: " + request.prompt())
            .call()
            .content();

        return new AskResponse(
            effectiveTopic,
            request.prompt(),
    aiReply,
            Instant.now()
            );
}
}
