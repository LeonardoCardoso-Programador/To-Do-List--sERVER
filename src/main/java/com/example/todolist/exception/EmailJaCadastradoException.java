package com.example.todolist.exception;

public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException(String email){ super("Email ja cadastrado: " + email);}
}
