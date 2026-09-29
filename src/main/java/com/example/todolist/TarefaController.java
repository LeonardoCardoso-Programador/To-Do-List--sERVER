package com.example.todolist;

import com.example.todolist.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;


@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    // Listar todas as tarefas
    @Operation(summary = "Lista todas as tarefas", description = "Retorna uma lista paginada de tarefas, com filtro opcional por status")
    @GetMapping
    public ResponseEntity<Page<Tarefas>> listarTodas(
            @RequestParam(required = false) Boolean concluida,
            Pageable pageable) {

        if (concluida != null) {
            return ResponseEntity.ok(tarefaService.listarPorStatus(concluida, pageable));
        } 
        return ResponseEntity.ok(tarefaService.listarTodas(pageable));
    }

    // Buscar uma tarefa pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Tarefas> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.buscarPorId(id));
    }

    // Criar uma nova tarefa
    @PostMapping
    public ResponseEntity<Tarefas> criar(@Valid @RequestBody Tarefas tarefa) {
        Tarefas novaTarefa = tarefaService.criar(tarefa);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaTarefa);
    }

    // Atualizar uma tarefa
    @PutMapping("/{id}")
    public ResponseEntity<Tarefas> atualizar(
            @PathVariable Long id,
           @Valid @RequestBody Tarefas tarefaAtualizada) {

        Tarefas tarefa = tarefaService.atualizar(id, tarefaAtualizada);
        return ResponseEntity.ok(tarefa);
    }

    // Apagar uma tarefa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        tarefaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}