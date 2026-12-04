package com.example.springaihello.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AskRequest(@NotBlank @Size(min =3,max = 1000) String prompt, String topic) {
}
