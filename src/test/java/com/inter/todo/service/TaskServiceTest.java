package com.inter.todo.service;

import com.inter.todo.dto.TaskDTO;
import com.inter.todo.dto.TaskResponseDTO;
import com.inter.todo.exception.InvalidTaskDataException;
import com.inter.todo.exception.TaskNotFoundException;
import com.inter.todo.model.Task;
import com.inter.todo.model.TaskStatus;
import com.inter.todo.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task sampleTask;
    private TaskDTO sampleTaskDTO;

    @BeforeEach
    void setUp() {
        sampleTask = new Task(
                "Tarefa Teste",
                "Descrição teste",
                TaskStatus.PENDING,
                null
        );

        sampleTask.setId(1L);
        sampleTask.setCreatedAt(LocalDateTime.now());
        sampleTask.setUpdatedAt(LocalDateTime.now());

        sampleTaskDTO = new TaskDTO(
                "Tarefa Teste",
                "Descrição teste",
                TaskStatus.PENDING,
                null
        );
    }

    @Test
    void testCreateTaskSuccess() {

        when(taskRepository.save(any(Task.class)))
                .thenReturn(sampleTask);

        TaskResponseDTO result =
                taskService.createTask(sampleTaskDTO);

        assertNotNull(result);
        assertEquals("Tarefa Teste", result.getTitle());
        assertEquals(TaskStatus.PENDING, result.getStatus());

        verify(taskRepository, times(1))
                .save(any(Task.class));
    }

    @Test
    void testCreateTaskShouldTrimTitle() {

        TaskDTO dto = new TaskDTO(
                "   Tarefa Teste   ",
                "Descrição",
                TaskStatus.PENDING,
                null
        );

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.setId(1L);
                    return task;
                });

        TaskResponseDTO result =
                taskService.createTask(dto);

        assertEquals("Tarefa Teste", result.getTitle());
    }

    @Test
    void testCreateTaskWithEmptyTitle() {

        TaskDTO invalidDTO =
                new TaskDTO("", "Descrição",
                        TaskStatus.PENDING, null);

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.createTask(invalidDTO)
        );
    }

    @Test
    void testCreateTaskWithNullTitle() {

        TaskDTO invalidDTO =
                new TaskDTO(null, "Descrição",
                        TaskStatus.PENDING, null);

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.createTask(invalidDTO)
        );
    }

    @Test
    void testGetTaskByIdSuccess() {

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(sampleTask));

        TaskResponseDTO result =
                taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals("Tarefa Teste", result.getTitle());

        verify(taskRepository, times(1))
                .findById(1L);
    }

    @Test
    void testGetTaskByIdNotFound() {

        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(999L)
        );
    }

    @Test
    void testListTasksWithoutFilter() {

        Page<Task> taskPage =
                new PageImpl<>(Arrays.asList(sampleTask));

        when(taskRepository.findAll(any(Pageable.class)))
                .thenReturn(taskPage);

        Page<TaskResponseDTO> result =
                taskService.listTasks(
                        null,
                        0,
                        10,
                        "createdAt"
                );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(taskRepository, times(1))
                .findAll(any(Pageable.class));
    }

    @Test
    void testListTasksWithStatusFilter() {

        Page<Task> taskPage =
                new PageImpl<>(Arrays.asList(sampleTask));

        when(taskRepository.findByStatus(
                eq(TaskStatus.PENDING),
                any(Pageable.class)))
                .thenReturn(taskPage);

        Page<TaskResponseDTO> result =
                taskService.listTasks(
                        TaskStatus.PENDING,
                        0,
                        10,
                        "createdAt"
                );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(taskRepository, times(1))
                .findByStatus(
                        eq(TaskStatus.PENDING),
                        any(Pageable.class)
                );
    }

    @Test
    void testListTasksWithNullSortField() {

        Page<Task> taskPage =
                new PageImpl<>(Arrays.asList(sampleTask));

        when(taskRepository.findAll(any(Pageable.class)))
                .thenReturn(taskPage);

        Page<TaskResponseDTO> result =
                taskService.listTasks(
                        null,
                        0,
                        10,
                        null
                );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(taskRepository)
                .findAll(any(Pageable.class));
    }

    @Test
    void testListTasksWithInvalidSortField() {

        InvalidTaskDataException exception =
                assertThrows(
                        InvalidTaskDataException.class,
                        () -> taskService.listTasks(
                                null,
                                0,
                                10,
                                "campoInvalido"
                        )
                );

        assertEquals(
                "Campo de ordenação inválido: campoInvalido",
                exception.getMessage()
        );
    }

    @Test
    void testListTasksWithInvalidPage() {

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.listTasks(
                        null,
                        -1,
                        10,
                        "createdAt"
                )
        );
    }

    @Test
    void testListTasksWithInvalidSize() {

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.listTasks(
                        null,
                        0,
                        0,
                        "createdAt"
                )
        );

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.listTasks(
                        null,
                        0,
                        101,
                        "createdAt"
                )
        );
    }

    @Test
    void testUpdateTaskSuccess() {

        TaskDTO updateDTO = new TaskDTO(
                "Tarefa Atualizada",
                "Nova descrição",
                TaskStatus.IN_PROGRESS,
                null
        );

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(sampleTask));

        TaskResponseDTO result =
                taskService.updateTask(1L, updateDTO);

        assertNotNull(result);
        assertEquals("Tarefa Atualizada", result.getTitle());
        assertEquals("Nova descrição", result.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());

        verify(taskRepository, times(1))
                .findById(1L);

        verify(taskRepository, never())
                .save(any(Task.class));
    }

    @Test
    void testUpdateTaskWithEmptyTitle() {

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(sampleTask));

        TaskDTO updateDTO = new TaskDTO(
                "",
                "Nova descrição",
                TaskStatus.IN_PROGRESS,
                null
        );

        assertThrows(
                InvalidTaskDataException.class,
                () -> taskService.updateTask(1L, updateDTO)
        );

        verify(taskRepository, never())
                .save(any(Task.class));
    }

    @Test
    void testUpdateTaskNotFound() {

        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.updateTask(
                        999L,
                        sampleTaskDTO
                )
        );
    }

    @Test
    void testDeleteTaskSuccess() {

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(sampleTask));

        taskService.deleteTask(1L);

        verify(taskRepository, times(1))
                .findById(1L);

        verify(taskRepository, times(1))
                .delete(sampleTask);
    }

    @Test
    void testDeleteTaskNotFound() {

        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.deleteTask(999L)
        );
    }
}