package com.example.springaihello.dto;

import java.time.Instant;

public record AskResponse(Long id,String topic, String question, String answer, Instant timestamp) {
}
