package com.example.todolist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TarefaRequest(

        @NotBlank(message = "O titulo nao pode ser vazio")
        @Size(max = 100, message = "Titulo deve ter menos que 100 caracteres")
        String titulo,
        @NotBlank(message = "A descricao nao pode ser vazia")
        @Size(max = 200, message = "descricao deve ter menos que 200 caracteres")
        String descricao,
        boolean concluida
) {


}
