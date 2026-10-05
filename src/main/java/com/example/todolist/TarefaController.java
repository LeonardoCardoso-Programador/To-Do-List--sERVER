package com.example.todolist;

import com.example.todolist.dto.TarefaAtualizarRequest;
import com.example.todolist.dto.TarefaCriarRequest;
import com.example.todolist.dto.TarefaResponse;
import com.example.todolist.mapper.TarefaMapper;
import com.example.todolist.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;
    private final TarefaMapper tarefaMapper;

    public TarefaController(TarefaService tarefaService, TarefaMapper tarefaMapper) {
        this.tarefaService = tarefaService;
        this.tarefaMapper = tarefaMapper;
    }

    // Listar todas as tarefas
    @Operation(summary = "Lista todas as tarefas", description = "Retorna uma lista paginada de tarefas, com filtro opcional por status")
    @GetMapping
    public ResponseEntity<Page<TarefaResponse>> listarTodas(
            @RequestParam(required = false) Boolean concluida,
            Pageable pageable) {

        Page<Tarefas> pagina;
        if (concluida != null) {
            pagina = tarefaService.listarPorStatus(concluida, pageable);
        } else {
            pagina = tarefaService.listarTodas(pageable);
        }
        return ResponseEntity.ok(pagina.map(tarefaMapper::toResponse));
    }

    // Buscar uma tarefa pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponse> buscarPorId(@PathVariable Long id) {
        Tarefas tarefa = tarefaService.buscarPorId(id);
        return ResponseEntity.ok(tarefaMapper.toResponse(tarefa));
    }

    // Criar uma nova tarefa
    @PostMapping
    public ResponseEntity<TarefaResponse> criar(@Valid @RequestBody TarefaCriarRequest request) {
        Tarefas nova = tarefaService.criar(tarefaMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaMapper.toResponse(nova));
    }

    // Atualizar uma tarefa
    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TarefaAtualizarRequest request) {

        Tarefas atualizada = tarefaService.atualizar(id, tarefaMapper.toEntity(request));
        return ResponseEntity.ok(tarefaMapper.toResponse(atualizada));
    }

    // Apagar uma tarefa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        tarefaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
