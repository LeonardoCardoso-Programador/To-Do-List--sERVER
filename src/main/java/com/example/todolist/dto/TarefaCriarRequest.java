package com.example.todolist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;

public record TarefaCriarRequest(

        @NotBlank(message = "O titulo nao pode ser vazio")
        @Size(max = 100, message = "Titulo deve ter menos que 100 caracteres")
        String titulo,

        @NotBlank(message = "A descricao nao pode ser vazia")
        @Size(max = 200, message = "descricao deve ter menos que 200 caracteres")
        String descricao,

        // Existe só para recusar: uma tarefa nova nasce sempre pendente.
        // Se o cliente enviar este campo (true ou false), a API responde 400.
        @Null(message = "O campo 'concluida' nao pode ser definido na criacao: toda tarefa nasce pendente")
        Boolean concluida
) {
}
