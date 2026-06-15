package com.inter.todo.exception;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Tarefa com ID " + id + " não encontrada");
    }

    public TaskNotFoundException(String message) {
        super(message);
    }
}
