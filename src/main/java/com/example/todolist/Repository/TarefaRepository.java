package com.example.todolist.Repository;

import com.example.todolist.Tarefas;
import com.example.todolist.Tarefas;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefas, Long> {
    Page<Tarefas> findByConcluida(boolean concluida, Pageable pageable);
}