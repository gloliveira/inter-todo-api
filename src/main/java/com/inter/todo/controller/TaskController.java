package com.inter.todo.controller;

import com.inter.todo.dto.TaskDTO;
import com.inter.todo.dto.TaskResponseDTO;
import com.inter.todo.model.TaskStatus;
import com.inter.todo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * POST /api/tasks - Cria uma nova tarefa
     */
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskResponseDTO createdTask = taskService.createTask(taskDTO);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    /**
     * GET /api/tasks/{id} - Obtém uma tarefa por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTask(@PathVariable Long id) {
        TaskResponseDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * GET /api/tasks - Lista tarefas com filtro e paginação
     * Parâmetros:
     *   - status: PENDING, IN_PROGRESS, COMPLETED (opcional)
     *   - page: número da página (padrão: 0)
     *   - size: tamanho da página (padrão: 10, máximo: 100)
     *   - sortBy: createdAt ou dueDate (padrão: createdAt)
     */
    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> listTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {

        Page<TaskResponseDTO> tasks = taskService.listTasks(status, page, size, sortBy);
        return ResponseEntity.ok(tasks);
    }

    /**
     * PUT /api/tasks/{id} - Atualiza uma tarefa existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDTO taskDTO) {

        TaskResponseDTO updatedTask = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * DELETE /api/tasks/{id} - Deleta uma tarefa
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
