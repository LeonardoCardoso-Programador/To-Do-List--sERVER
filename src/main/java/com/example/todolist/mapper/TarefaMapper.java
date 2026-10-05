package com.example.todolist.mapper;

import com.example.todolist.Tarefas;
import com.example.todolist.dto.TarefaRequest;
import com.example.todolist.dto.TarefaResponse;
import org.springframework.stereotype.Component;

@Component
public class TarefaMapper {

    public Tarefas toEntity(TarefaRequest request) {
        return new Tarefas(
                request.titulo(),
                request.descricao(),
                request.concluida(),
                null // a data de criação é preenchida pelo Service
        );
    }

    public TarefaResponse toResponse(Tarefas tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.isConcluida(),
                tarefa.getDataCriacao()
        );
    }
}
