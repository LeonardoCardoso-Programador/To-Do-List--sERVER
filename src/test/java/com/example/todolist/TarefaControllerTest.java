package com.example.todolist;

import com.example.todolist.exception.TarefaNaoEncontradaException;
import com.example.todolist.mapper.TarefaMapper;
import com.example.todolist.service.TarefaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;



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
}
