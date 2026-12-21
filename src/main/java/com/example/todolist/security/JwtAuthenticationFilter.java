package com.example.todolist.security;

import com.example.todolist.repository.UsuarioRepository;
import com.example.todolist.service.TokenService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                String email = tokenService.extrairEmail(token);
                usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            usuario.getEmail(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPapel())));
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            } catch (JwtException e) {
                // token inválido, adulterado ou expirado: segue sem autenticar
            }
        }

        chain.doFilter(request, response);
    }
}