package com.example.todolist.service;

import com.example.todolist.dto.usuarios.RegistroRequest;
import com.example.todolist.entity.Usuario;
import com.example.todolist.exception.EmailJaCadastradoException;
import com.example.todolist.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registrar_quandoEmailNaoExiste_salvaComHashEPapelUser() {
        // Arrange: o e-mail esta livre e o encoder falso devolve um hash conhecido
        RegistroRequest request = new RegistroRequest("Leo", "leo@email.com", "12345678");
        when(usuarioRepository.existsByEmail("leo@email.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("hash-falso");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        usuarioService.registrar(request);

        // Assert: captura o Usuario que foi enviado ao save e confere os campos
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario salvo = captor.getValue();

        assertEquals("Leo", salvo.getNome());
        assertEquals("leo@email.com", salvo.getEmail());
        assertEquals("hash-falso", salvo.getSenha());
        assertNotEquals("12345678", salvo.getSenha()); // a senha nunca vai em texto puro
        assertEquals("USER", salvo.getPapel());
    }

    @Test
    void registrar_devolveOUsuarioSalvo() {
        // Arrange: o save devolve um usuario que ja tem id (como o banco faria)
        RegistroRequest request = new RegistroRequest("Leo", "leo@email.com", "12345678");
        Usuario salvoNoBanco = new Usuario("Leo", "leo@email.com", "hash-falso", "USER");
        salvoNoBanco.setId(1L);
        when(usuarioRepository.existsByEmail("leo@email.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("hash-falso");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(salvoNoBanco);

        // Act
        Usuario resultado = usuarioService.registrar(request);

        // Assert: o service devolve exatamente o que o repository salvou
        assertEquals(salvoNoBanco, resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void registrar_quandoEmailJaExiste_lancaExcecaoENaoSalva() {
        // Arrange: o repository falso diz que o e-mail ja existe
        RegistroRequest request = new RegistroRequest("Leo", "leo@email.com", "12345678");
        when(usuarioRepository.existsByEmail("leo@email.com")).thenReturn(true);

        // Act + Assert
        assertThrows(EmailJaCadastradoException.class,
                () -> usuarioService.registrar(request));

        // Assert: nada foi salvo e a senha nem chegou a virar hash
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
}
