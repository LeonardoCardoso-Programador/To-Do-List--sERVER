package com.example.todolist.service;

import com.example.todolist.Tarefas;
import com.example.todolist.entity.Usuario;
import com.example.todolist.repository.TarefaRepository;
import com.example.todolist.exception.TarefaNaoEncontradaException;
import com.example.todolist.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    public TarefaService(TarefaRepository tarefaRepository, UsuarioRepository usuarioRepository) {
        this.tarefaRepository = tarefaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Page<Tarefas> listarTodas(String email, Pageable pageable) {
        return tarefaRepository.findByUsuarioEmail(email, pageable);
    }

    public Page<Tarefas> listarPorStatus(String email, boolean concluida, Pageable pageable) {
        return tarefaRepository.findByUsuarioEmailAndConcluida(email, concluida, pageable);
    }

    public Tarefas buscarPorId(Long id, String email) {
        return tarefaRepository.findByIdAndUsuarioEmail(id, email)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }

    public Tarefas criar(Tarefas tarefa, String email) {
        if (tarefa.getTitulo() == null || tarefa.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
        Usuario dono = usuarioRepository.findByEmail(email).orElseThrow();
        tarefa.setUsuario(dono);
        tarefa.setConcluida(false);
        tarefa.setDataCriacao(LocalDate.now());
        return tarefaRepository.save(tarefa);
    }

    public Tarefas atualizar(Long id, Tarefas tarefaAtualizada, String email) {
        Tarefas tarefa = buscarPorId(id, email);
        tarefa.setTitulo(tarefaAtualizada.getTitulo());
        tarefa.setDescricao(tarefaAtualizada.getDescricao());
        tarefa.setConcluida(tarefaAtualizada.isConcluida());
        return tarefaRepository.save(tarefa);
    }

    public void deletar(Long id, String email) {
        Tarefas tarefa = buscarPorId(id, email);
        tarefaRepository.delete(tarefa);
    }
}