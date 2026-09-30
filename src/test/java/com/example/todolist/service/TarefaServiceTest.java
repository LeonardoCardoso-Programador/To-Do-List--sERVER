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

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

}
