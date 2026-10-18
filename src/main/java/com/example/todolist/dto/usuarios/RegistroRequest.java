package com.example.todolist.dto.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "O nome nao pode ser vazio")
        @Size(max = 255, message = "O nome deve ter no maximo 255 caracteres")
        String nome,

        @NotBlank(message = "O email nao pode ser vazio")
        @Email(message = "Email invalido")
        @Size(max = 255, message = "O email deve ter no maximo 255 caracteres")
        String email,

        @NotBlank(message = "A senha nao pode ser vazia")
        @Size(min = 8, message = "A senha deve ter no minimo 8 caracteres")
        String senha
) {
}
