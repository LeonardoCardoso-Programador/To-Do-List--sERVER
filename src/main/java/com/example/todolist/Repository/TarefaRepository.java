package com.example.todolist.Repository;

import com.example.todolist.Tarefas;
import com.example.todolist.Tarefas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefas, Long> {
}