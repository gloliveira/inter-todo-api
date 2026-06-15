package com.inter.todo.service;

import com.inter.todo.dto.TaskDTO;
import com.inter.todo.dto.TaskResponseDTO;
import com.inter.todo.exception.InvalidTaskDataException;
import com.inter.todo.exception.TaskNotFoundException;
import com.inter.todo.model.Task;
import com.inter.todo.model.TaskStatus;
import com.inter.todo.repository.TaskRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class TaskService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("createdAt", "dueDate");

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }


    public TaskResponseDTO createTask(TaskDTO taskDTO) {

        validateTitle(taskDTO.getTitle());

        Task task = new Task();
        task.setTitle(taskDTO.getTitle().trim());
        task.setDescription(taskDTO.getDescription());
        task.setStatus(
                taskDTO.getStatus() != null
                        ? taskDTO.getStatus()
                        : TaskStatus.PENDING
        );
        task.setDueDate(taskDTO.getDueDate());

        return new TaskResponseDTO(taskRepository.save(task));
    }


    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return new TaskResponseDTO(findTaskById(id));
    }


    @Transactional(readOnly = true)
    public Page<TaskResponseDTO> listTasks(
            TaskStatus status,
            int page,
            int size,
            String sortBy) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                buildSort(sortBy)
        );

        Page<Task> tasks = status != null
                ? taskRepository.findByStatus(status, pageable)
                : taskRepository.findAll(pageable);

        return tasks.map(TaskResponseDTO::new);
    }


    public TaskResponseDTO updateTask(Long id, TaskDTO taskDTO) {

        Task task = findTaskById(id);

        if (taskDTO.getTitle() != null) {
            validateTitle(taskDTO.getTitle());
            task.setTitle(taskDTO.getTitle().trim());
        }

        if (taskDTO.getDescription() != null) {
            task.setDescription(taskDTO.getDescription());
        }

        if (taskDTO.getStatus() != null) {
            task.setStatus(taskDTO.getStatus());
        }

        if (taskDTO.getDueDate() != null) {
            task.setDueDate(taskDTO.getDueDate());
        }


        return new TaskResponseDTO(task);
    }


    public void deleteTask(Long id) {
        taskRepository.delete(findTaskById(id));
    }


    private Task findTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    private void validateTitle(String title) {

        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskDataException(
                    "Título da tarefa não pode estar vazio"
            );
        }
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new InvalidTaskDataException(
                    "Página não pode ser negativa"
            );
        }

        if (size <= 0 || size > 100) {
            throw new InvalidTaskDataException(
                    "Tamanho da página deve estar entre 1 e 100"
            );
        }
    }

    private Sort buildSort(String sortBy) {

        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidTaskDataException(
                    "Campo de ordenação inválido: " + sortBy
            );
        }

        return switch (sortBy) {
            case "dueDate" ->
                    Sort.by(Sort.Direction.ASC, "dueDate");

            default ->
                    Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}