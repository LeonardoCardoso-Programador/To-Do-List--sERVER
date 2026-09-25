package com.example.todolist.Service;

import com.example.todolist.Tarefas;
import com.example.todolist.Repository.TarefaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.util.List;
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
                .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
    }

    public Tarefas criar(Tarefas tarefa) {
        if (tarefa.getTitulo() == null || tarefa.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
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
        tarefaRepository.deleteById(id);
    }

}


