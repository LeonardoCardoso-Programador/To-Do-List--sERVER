package com.example.todolist.exception;

import jakarta.validation.constraints.Email;

public class EmailJaCadastradoExeption extends RuntimeException {

    public EmailJaCadastradoExeption(String email){ super("Email ja cadastrado: " + email);}
}
