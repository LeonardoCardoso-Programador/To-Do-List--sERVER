package com.example.todolist.mapper;

import com.example.todolist.dto.usuarios.UsuarioResponse;
import com.example.todolist.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {
    public UsuarioResponse toResponse(Usuario usuario){
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
