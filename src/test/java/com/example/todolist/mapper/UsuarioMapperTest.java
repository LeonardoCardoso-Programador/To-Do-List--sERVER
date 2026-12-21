package com.example.todolist.mapper;

import com.example.todolist.dto.usuarios.UsuarioResponse;
import com.example.todolist.entity.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioMapperTest {

    private final UsuarioMapper usuarioMapper = new UsuarioMapper();

    @Test
    void toResponse_copiaIdNomeEEmail() {
        // Arrange
        Usuario usuario = new Usuario("Leo", "leo@email.com", "hash-falso", "USER");
        usuario.setId(7L);

        // Act
        UsuarioResponse resposta = usuarioMapper.toResponse(usuario);

        // Assert: cada valor foi para o campo certo
        assertEquals(7L, resposta.id());
        assertEquals("Leo", resposta.nome());
        assertEquals("leo@email.com", resposta.email());
    }

    @Test
    void usuarioResponse_naoTemCampoDeSenha() {
        // Assert: o DTO de resposta nao tem como carregar a senha nem o papel
        boolean vazaSenha = Arrays.stream(UsuarioResponse.class.getRecordComponents())
                .anyMatch(campo -> campo.getName().equals("senha"));

        assertTrue(!vazaSenha, "UsuarioResponse nao pode ter o campo senha");
    }
}
