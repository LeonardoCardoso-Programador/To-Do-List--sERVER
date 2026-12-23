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
import org.springframework.security.core.Authentication;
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

    // Listar as tarefas do usuário logado
    @Operation(summary = "Lista as tarefas do usuário logado", description = "Retorna uma lista paginada das tarefas do dono do token, com filtro opcional por status")
    @GetMapping
    public ResponseEntity<Page<TarefaResponse>> listarTodas(
            @RequestParam(required = false) Boolean concluida,
            Pageable pageable,
            Authentication authentication) {

        String email = authentication.getName();

        Page<Tarefas> pagina;
        if (concluida != null) {
            pagina = tarefaService.listarPorStatus(email, concluida, pageable);
        } else {
            pagina = tarefaService.listarTodas(email, pageable);
        }
        return ResponseEntity.ok(pagina.map(tarefaMapper::toResponse));
    }

    // Buscar uma tarefa pelo ID (somente se for do usuário logado)
    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponse> buscarPorId(@PathVariable Long id,
                                                      Authentication authentication) {
        Tarefas tarefa = tarefaService.buscarPorId(id, authentication.getName());
        return ResponseEntity.ok(tarefaMapper.toResponse(tarefa));
    }

    // Criar uma nova tarefa (o dono vem do token)
    @PostMapping
    public ResponseEntity<TarefaResponse> criar(@Valid @RequestBody TarefaCriarRequest request,
                                                Authentication authentication) {
        Tarefas nova = tarefaService.criar(tarefaMapper.toEntity(request), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaMapper.toResponse(nova));
    }

    // Atualizar uma tarefa (somente se for do usuário logado)
    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TarefaAtualizarRequest request,
            Authentication authentication) {

        Tarefas atualizada = tarefaService.atualizar(id, tarefaMapper.toEntity(request), authentication.getName());
        return ResponseEntity.ok(tarefaMapper.toResponse(atualizada));
    }

    // Apagar uma tarefa (somente se for do usuário logado)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id,
                                        Authentication authentication) {
        tarefaService.deletar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
