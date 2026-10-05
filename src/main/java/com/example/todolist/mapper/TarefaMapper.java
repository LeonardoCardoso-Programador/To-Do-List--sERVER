package com.example.todolist.mapper;

import com.example.todolist.Tarefas;
import com.example.todolist.dto.TarefaAtualizarRequest;
import com.example.todolist.dto.TarefaCriarRequest;
import com.example.todolist.dto.TarefaResponse;
import org.springframework.stereotype.Component;

@Component
public class TarefaMapper {

    public Tarefas toEntity(TarefaCriarRequest request) {
        return new Tarefas(
                request.titulo(),
                request.descricao(),
                false,
                null // a data de criação é preenchida pelo Service
        );
    }

    public Tarefas toEntity(TarefaAtualizarRequest request){
        return new Tarefas(
                request.titulo(),
                request.descricao(),
                request.concluida(),
                null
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
