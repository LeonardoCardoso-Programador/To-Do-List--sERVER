package com.example.todolist.service;

import com.example.todolist.Tarefas;
import com.example.todolist.exception.TarefaNaoEncontradaException;
import com.example.todolist.repository.TarefaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void buscarPorId_quandoNaoExiste_lancaExcecao(){
        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(TarefaNaoEncontradaException.class, () -> tarefaService.buscarPorId(99L));
    }

    @Test
    void buscarPorId_QuandoExiste_NaoLancaExecao(){
        Tarefas tarefa = new Tarefas("Estudar", "Revisar testes", false, LocalDate.now());
        when(tarefaRepository.findById(99L)).thenReturn(Optional.of(tarefa));

        Tarefas resultado = tarefaService.buscarPorId(99L);
        assertEquals(tarefa, resultado);
    }

    @Test
    void criar_Verifica_DataCriacaoCorreta(){

      Tarefas tarefa = new Tarefas();

      tarefa.setTitulo("Teste DataCriacao");
      when(tarefaRepository.save(any(Tarefas.class)))
              .thenAnswer(invocation -> invocation.getArgument(0));

      Tarefas resultado = tarefaService.criar(tarefa);

      assertEquals(LocalDate.now(), resultado.getDataCriacao());
      verify(tarefaRepository).save(tarefa);
    }

    @Test
    void deletar_quandoIdNaoexiste_lancaExececaoEnaoApaga(){

        // Arrange: o banco falso diz que o id 99 não existe
        when(tarefaRepository.existsById(99L)).thenReturn(false);

        // Act + Assert: deve lançar a exceção
        assertThrows(TarefaNaoEncontradaException.class, () -> tarefaService.deletar(99L));

        // Assert: e o deleteById nunca pode ter sido chamado
        verify(tarefaRepository, never()).deleteById(99L);
    }

    @Test
    void deletar_quandoIdExiste_apagaATarefa() {
        // Arrange: o banco falso diz que o id 5 existe
        when(tarefaRepository.existsById(5L)).thenReturn(true);

        // Act: chamar o metodo
        tarefaService.deletar(5L);

        // Assert: o deleteById foi chamado com o id 5
        verify(tarefaRepository).deleteById(5L);
    }

    @Test
    void atualizar_quandoIdExiste_copiaOsCamposESalva() {
        // Arrange: tarefa que ja esta no banco e os novos dados
        Tarefas existente = new Tarefas("Titulo antigo", "Descricao antiga", false, LocalDate.now());
        Tarefas novosDados = new Tarefas("Titulo novo", "Descricao nova", true, null);
        when(tarefaRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(tarefaRepository.save(any(Tarefas.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Tarefas resultado = tarefaService.atualizar(5L, novosDados);

        // Assert: os tres campos foram copiados e a tarefa foi salva
        assertEquals("Titulo novo", resultado.getTitulo());
        assertEquals("Descricao nova", resultado.getDescricao());
        assertEquals(true, resultado.isConcluida());
        verify(tarefaRepository).save(existente);
    }

    @Test
    void atualizar_quandoIdNaoExiste_lancaExcecaoENaoSalva() {
        // Arrange: o banco falso nao acha o id 99
        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());
        Tarefas novosDados = new Tarefas("Titulo novo", "Descricao nova", true, null);

        // Act + Assert
        assertThrows(TarefaNaoEncontradaException.class,
                () -> tarefaService.atualizar(99L, novosDados));

        // Assert: nada foi salvo
        verify(tarefaRepository, never()).save(any(Tarefas.class));
    }

    @Test
    void listarTodas_repassaAPaginaDoRepository() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Tarefas tarefa = new Tarefas("Estudar", "Revisar testes", false, LocalDate.now());
        Page<Tarefas> pagina = new PageImpl<>(List.of(tarefa));
        when(tarefaRepository.findAll(pageable)).thenReturn(pagina);

        // Act
        Page<Tarefas> resultado = tarefaService.listarTodas(pageable);

        // Assert
        assertEquals(pagina, resultado);
    }

    @Test
    void listarPorStatus_usaOFiltroDoRepository() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Tarefas tarefa = new Tarefas("Estudar", "Revisar testes", true, LocalDate.now());
        Page<Tarefas> pagina = new PageImpl<>(List.of(tarefa));
        when(tarefaRepository.findByConcluida(true, pageable)).thenReturn(pagina);

        // Act
        Page<Tarefas> resultado = tarefaService.listarPorStatus(true, pageable);

        // Assert: devolveu a pagina filtrada e nao usou o findAll
        assertEquals(pagina, resultado);
        verify(tarefaRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void criar_quandoVemConcluidaTrue_forcaFalse() {
        // Arrange: o cliente tenta criar uma tarefa ja concluida
        Tarefas tarefa = new Tarefas("Estudar", "Revisar testes", true, null);
        when(tarefaRepository.save(any(Tarefas.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Tarefas resultado = tarefaService.criar(tarefa);

        // Assert: a tarefa nova tem de nascer pendente (false).
        // Se o Service deixar passar true, este teste reprova.
        assertFalse(resultado.isConcluida());
        verify(tarefaRepository).save(tarefa);
    }

}
