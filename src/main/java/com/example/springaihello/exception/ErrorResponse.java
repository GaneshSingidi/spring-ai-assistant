package com.example.springaihello.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        int status,
        String error,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
}



