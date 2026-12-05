package com.example.springaihello.dto;

import jakarta.validation.constraints.NotBlank;

public record IngestRequest(
        @NotBlank(message = "Title must not be empty")
        String title,

        @NotBlank(message = "Content must not be empty")
        String content
) {
}
