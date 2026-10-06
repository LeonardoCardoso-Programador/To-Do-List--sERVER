package com.example.todolist;

import com.example.todolist.exception.TarefaNaoEncontradaException;
import com.example.todolist.mapper.TarefaMapper;
import com.example.todolist.service.TarefaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;



@WebMvcTest(TarefaController.class)
@Import(TarefaMapper.class)
class TarefaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarefaService tarefaService;

    @Test
    void buscarPorID_quandoExiste_retorna200Ejson() throws Exception {

        Tarefas tarefa = new Tarefas("Estudar", "Estudar testes", false, LocalDate.of(2026, 9, 30));

        when(tarefaService.buscarPorId(5L)).thenReturn(tarefa);

        mockMvc.perform(get("/tarefas/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Estudar"));


    }

    @Test
    void buscarPorId_quandoNaoExiste_retorna404ComMensagem() throws Exception {

        when(tarefaService.buscarPorId(99L)).thenThrow(new TarefaNaoEncontradaException(99L));

        mockMvc.perform(get("/tarefas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Tarefa com id 99 não encontrada"));
    }

    @Test
    void deletar_quandoExiste_retorna204SemCorpo() throws Exception {

        mockMvc.perform(delete("/tarefas/5"))
                .andExpect(status().isNoContent());

        verify(tarefaService).deletar(5L);
    }

    @Test
    void criar_comTituloVazio_retorna400ENaoChamaOService() throws Exception {

        String json = """
                {"titulo": "", "descricao": "Estudar testes", "concluida": true}
                """;

        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verify(tarefaService, never()).criar(any(Tarefas.class));
    }

    @Test
    void criar_comConcluidaDefinida_retorna400ENaoChamaOService() throws Exception {

        String json = """
                {"titulo": "Estudar", "descricao": "Estudar testes", "concluida": true}
                """;

        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.concluida").exists());

        verify(tarefaService, never()).criar(any(Tarefas.class));
    }

    @Test
    void criar_comDadosValidos_retorna201ETarefaResponse() throws Exception {
        // Arrange: o Service devolve a tarefa ja salva, com id e data
        Tarefas salva = new Tarefas("Estudar", "Estudar testes", false, LocalDate.of(2026, 9, 30));
        salva.setId(7L);
        when(tarefaService.criar(any(Tarefas.class))).thenReturn(salva);

        String json = """
                {"titulo": "Estudar", "descricao": "Estudar testes"}
                """;

        // Act + Assert
        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.titulo").value("Estudar"))
                .andExpect(jsonPath("$.concluida").value(false))
                .andExpect(jsonPath("$.dataCriacao").value("2026-09-30"));
    }

    @Test
    void atualizar_comDadosValidos_retorna200ETarefaAtualizada() throws Exception {
        // Arrange
        Tarefas atualizada = new Tarefas("Estudar DTOs", "Ler e praticar", true, LocalDate.of(2026, 9, 30));
        atualizada.setId(5L);
        when(tarefaService.atualizar(eq(5L), any(Tarefas.class))).thenReturn(atualizada);

        String json = """
                {"titulo": "Estudar DTOs", "descricao": "Ler e praticar", "concluida": true}
                """;

        // Act + Assert
        mockMvc.perform(put("/tarefas/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.titulo").value("Estudar DTOs"))
                .andExpect(jsonPath("$.concluida").value(true));
    }

    @Test
    void atualizar_quandoNaoExiste_retorna404ComMensagem() throws Exception {
        // Arrange
        when(tarefaService.atualizar(eq(99L), any(Tarefas.class)))
                .thenThrow(new TarefaNaoEncontradaException(99L));

        String json = """
                {"titulo": "Estudar", "descricao": "Estudar testes", "concluida": false}
                """;

        // Act + Assert
        mockMvc.perform(put("/tarefas/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Tarefa com id 99 não encontrada"));
    }

    @Test
    void atualizar_comTituloVazio_retorna400ENaoChamaOService() throws Exception {
        String json = """
                {"titulo": "", "descricao": "Estudar testes", "concluida": false}
                """;

        mockMvc.perform(put("/tarefas/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").exists());

        verify(tarefaService, never()).atualizar(anyLong(), any(Tarefas.class));
    }

    @Test
    void listarTodas_comFiltroConcluida_retornaPaginaEUsaListarPorStatus() throws Exception {
        // Arrange
        Tarefas tarefa = new Tarefas("Estudar", "Estudar testes", true, LocalDate.of(2026, 9, 30));
        tarefa.setId(1L);
        when(tarefaService.listarPorStatus(eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa)));

        // Act + Assert
        mockMvc.perform(get("/tarefas").param("concluida", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Estudar"))
                .andExpect(jsonPath("$.content[0].concluida").value(true));

        verify(tarefaService, never()).listarTodas(any(Pageable.class));
    }
}
