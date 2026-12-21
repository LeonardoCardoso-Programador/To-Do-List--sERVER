package com.example.todolist.service;

import com.example.todolist.dto.usuarios.RegistroRequest;
import com.example.todolist.entity.Usuario;
import com.example.todolist.exception.EmailJaCadastradoException;
import com.example.todolist.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        String hash = passwordEncoder.encode(request.senha());

        Usuario usuario = new Usuario(request.nome(), request.email(), hash, "USER");

        return usuarioRepository.save(usuario);
    }

    public Page<Usuario> listarTodos(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }
}
