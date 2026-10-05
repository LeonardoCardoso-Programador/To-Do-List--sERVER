package com.example.todolist.service;

import com.example.todolist.Tarefas;
import com.example.todolist.repository.TarefaRepository;
import com.example.todolist.exception.TarefaNaoEncontradaException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;

    public TarefaService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }


    public Page<Tarefas> listarTodas(Pageable pageable) {
        return tarefaRepository.findAll(pageable);
    }

    public Page<Tarefas> listarPorStatus(boolean concluida, Pageable pageable) {
        return tarefaRepository.findByConcluida(concluida, pageable);
    }

    public Tarefas buscarPorId(Long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }

    public Tarefas criar(Tarefas tarefa) {
        if (tarefa.getTitulo() == null || tarefa.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
        tarefa.setConcluida(false);
        tarefa.setDataCriacao(LocalDate.now());
        return tarefaRepository.save(tarefa);
    }

    public Tarefas atualizar(Long id, Tarefas tarefaAtualizada) {
        Tarefas tarefa = buscarPorId(id);
        tarefa.setTitulo(tarefaAtualizada.getTitulo());
        tarefa.setDescricao(tarefaAtualizada.getDescricao());
        tarefa.setConcluida(tarefaAtualizada.isConcluida());
        return tarefaRepository.save(tarefa);
    }

    public void deletar(Long id) {
        if (!tarefaRepository.existsById(id)) {
            throw new TarefaNaoEncontradaException(id);
        }
        tarefaRepository.deleteById(id);
    }

}


