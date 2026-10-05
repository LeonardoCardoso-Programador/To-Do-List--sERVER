package com.example.todolist.dto;

import java.time.LocalDate;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        boolean concluida,
        LocalDate dataCriacao
) {
}
