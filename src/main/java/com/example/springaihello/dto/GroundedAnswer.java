package com.example.springaihello.dto;

public record GroundedAnswer(
        String answer,
        String sourceTitle,
        boolean foundInContext
) {
}
