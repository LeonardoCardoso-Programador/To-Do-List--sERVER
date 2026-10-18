package com.example.todolist.dto.usuarios;

public record UsuarioResponse(
        Long id,
        String nome,
        String email
) {
}
