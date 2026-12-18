package com.example.todolist.controller;

import com.example.todolist.dto.usuarios.RegistroRequest;
import com.example.todolist.dto.usuarios.UsuarioResponse;
import com.example.todolist.entity.Usuario;
import com.example.todolist.mapper.UsuarioMapper;
import com.example.todolist.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    public AuthController(UsuarioService usuarioService, UsuarioMapper usuarioMapper) {
        this.usuarioService = usuarioService;
        this.usuarioMapper = usuarioMapper;
    }

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario novo = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioMapper.toResponse(novo));
    }
}