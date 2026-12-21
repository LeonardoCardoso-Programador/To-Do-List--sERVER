package com.example.todolist.dto.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record TokenResponse(
        String token
) {
}