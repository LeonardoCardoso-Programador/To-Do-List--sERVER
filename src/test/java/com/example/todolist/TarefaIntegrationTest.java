package com.example.todolist;

import com.example.todolist.repository.TarefaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TarefaIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private MockMvc mockMvc;
    @Autowired private TarefaRepository tarefaRepository;

    @BeforeEach
    void limparBanco() {
        tarefaRepository.deleteAll();
    }

    @Test
    void contextoSobeComBancoReal() {
    }

    @Test
    void criarEBuscarTarefa_fluxoCompleto_retornaTarefaCriada() throws Exception {
        // 1. POST /tarefas com titulo e descricao (sem 'concluida') -> 201
        String json = """
                {
                  "titulo": "Estudar integracao",
                  "descricao": "Testar a API com banco real"
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        // 2. Extrai o id gerado pelo banco
        String corpo = resultado.getResponse().getContentAsString();
        Integer id = JsonPath.read(corpo, "$.id");

        // 3. GET /tarefas/{id} -> 200 com os dados salvos
        mockMvc.perform(get("/tarefas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Estudar integracao"))
                .andExpect(jsonPath("$.concluida").value(false));
    }

    // ---------- Metodo auxiliar ----------

    private long criarTarefa(String titulo, String descricao) throws Exception {
        String json = """
                {"titulo": "%s", "descricao": "%s"}
                """.formatted(titulo, descricao);

        MvcResult resultado = mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    // ---------- UPDATE ----------

    @Test
    void atualizarTarefa_comDadosValidos_persisteAlteracoes() throws Exception {
        long id = criarTarefa("Titulo antigo", "Descricao antiga");

        String json = """
                {"titulo": "Titulo novo", "descricao": "Descricao nova", "concluida": true}
                """;

        mockMvc.perform(put("/tarefas/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        // Busca de novo para provar que a mudanca foi gravada no banco
        mockMvc.perform(get("/tarefas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Titulo novo"))
                .andExpect(jsonPath("$.descricao").value("Descricao nova"))
                .andExpect(jsonPath("$.concluida").value(true));
    }

    @Test
    void atualizarTarefa_naoAlteraDataDeCriacao() throws Exception {
        long id = criarTarefa("Tarefa", "Descricao");
        String dataOriginal = JsonPath.read(
                mockMvc.perform(get("/tarefas/" + id)).andReturn().getResponse().getContentAsString(),
                "$.dataCriacao");

        String json = """
                {"titulo": "Outro titulo", "descricao": "Outra descricao", "concluida": false}
                """;
        mockMvc.perform(put("/tarefas/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefas/" + id))
                .andExpect(jsonPath("$.dataCriacao").value(dataOriginal));
    }

    @Test
    void atualizarTarefa_idInexistente_retorna404() throws Exception {
        String json = """
                {"titulo": "Titulo", "descricao": "Descricao", "concluida": false}
                """;

        mockMvc.perform(put("/tarefas/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    void deletarTarefa_existente_removeDoBanco() throws Exception {
        long id = criarTarefa("Para deletar", "Sera removida");

        mockMvc.perform(delete("/tarefas/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/tarefas/" + id))
                .andExpect(status().isNotFound());
        assertEquals(0, tarefaRepository.count());
    }

    @Test
    void deletarTarefa_idInexistente_retorna404() throws Exception {
        mockMvc.perform(delete("/tarefas/9999"))
                .andExpect(status().isNotFound());
    }

    // ---------- READ ----------

    @Test
    void buscarTarefa_idInexistente_retorna404() throws Exception {
        mockMvc.perform(get("/tarefas/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Tarefa com id 9999 não encontrada"));
    }

    @Test
    void listarTarefas_retornaTodasAsCriadas() throws Exception {
        criarTarefa("Primeira", "Descricao 1");
        criarTarefa("Segunda", "Descricao 2");

        mockMvc.perform(get("/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void listarTarefas_comFiltroConcluida_retornaApenasConcluidas() throws Exception {
        long idPendente = criarTarefa("Pendente", "Continua pendente");
        long idConcluida = criarTarefa("Concluida", "Vai ser concluida");

        String json = """
                {"titulo": "Concluida", "descricao": "Vai ser concluida", "concluida": true}
                """;
        mockMvc.perform(put("/tarefas/" + idConcluida)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefas").param("concluida", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Concluida"));

        mockMvc.perform(get("/tarefas").param("concluida", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Pendente"));
    }

    // ---------- Validacao ponta a ponta ----------

    @Test
    void criarTarefa_comTituloVazio_retorna400ENaoGravaNada() throws Exception {
        String json = """
                {"titulo": "", "descricao": "Descricao"}
                """;

        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        assertEquals(0, tarefaRepository.count());
    }

    @Test
    void criarTarefa_comConcluidaDefinida_retorna400ENaoGravaNada() throws Exception {
        String json = """
                {"titulo": "Titulo", "descricao": "Descricao", "concluida": true}
                """;

        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        assertEquals(0, tarefaRepository.count());
    }
}
