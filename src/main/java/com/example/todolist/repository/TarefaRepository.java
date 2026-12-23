package com.example.todolist.repository;

import com.example.todolist.Tarefas;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefas, Long> {
    Page<Tarefas> findByConcluida(boolean concluida, Pageable pageable);

    Page<Tarefas> findByUsuarioEmail(String email, Pageable pageable);

    Page<Tarefas> findByUsuarioEmailAndConcluida(String email, boolean concluida, Pageable pageable);

    Optional<Tarefas> findByIdAndUsuarioEmail(Long id, String email);
}