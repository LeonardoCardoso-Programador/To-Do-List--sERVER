package com.example.todolist.controller;

import com.example.todolist.dto.usuarios.LoginRequest;
import com.example.todolist.dto.usuarios.RegistroRequest;
import com.example.todolist.dto.usuarios.TokenResponse;
import com.example.todolist.dto.usuarios.UsuarioResponse;
import com.example.todolist.entity.Usuario;
import com.example.todolist.mapper.UsuarioMapper;
import com.example.todolist.service.AuthService;
import com.example.todolist.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    private final AuthService authService;

    public AuthController(UsuarioService usuarioService,
                          UsuarioMapper usuarioMapper,
                          AuthService authService) {
        this.usuarioService = usuarioService;
        this.usuarioMapper = usuarioMapper;
        this.authService = authService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario novo = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioMapper.toResponse(novo));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    // TEMPORÁRIO: como esta rota esta em /auth/**, ela e publica. Quando o JWT estiver pronto,
    // mover para um UsuarioController em /usuarios, protegido (so ADMIN).
    @GetMapping("/usuarios")
    public ResponseEntity<Page<UsuarioResponse>> listarUsuarios(Pageable pageable) {
        Page<Usuario> pagina = usuarioService.listarTodos(pageable);
        return ResponseEntity.ok(pagina.map(usuarioMapper::toResponse));
    }
}
