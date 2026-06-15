package com.inter.todo.controller;

import com.inter.todo.dto.TaskDTO;
import com.inter.todo.dto.TaskResponseDTO;
import com.inter.todo.model.TaskStatus;
import com.inter.todo.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private TaskDTO sampleTaskDTO;
    private TaskResponseDTO sampleTaskResponseDTO;

    @BeforeEach
    void setUp() {
        sampleTaskDTO = new TaskDTO("Test Task", "Test Description", TaskStatus.PENDING, null);

        sampleTaskResponseDTO = new TaskResponseDTO();
        sampleTaskResponseDTO.setId(1L);
        sampleTaskResponseDTO.setTitle("Test Task");
        sampleTaskResponseDTO.setDescription("Test Description");
        sampleTaskResponseDTO.setStatus(TaskStatus.PENDING);
        sampleTaskResponseDTO.setCreatedAt(LocalDateTime.now());
        sampleTaskResponseDTO.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateTaskSuccess() {
        when(taskService.createTask(any(TaskDTO.class))).thenReturn(sampleTaskResponseDTO);

        ResponseEntity<TaskResponseDTO> response = taskController.createTask(sampleTaskDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test Task", response.getBody().getTitle());
        verify(taskService, times(1)).createTask(any(TaskDTO.class));
    }

    @Test
    void testGetTaskSuccess() {
        when(taskService.getTaskById(1L)).thenReturn(sampleTaskResponseDTO);

        ResponseEntity<TaskResponseDTO> response = taskController.getTask(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(taskService, times(1)).getTaskById(1L);
    }

    @Test
    void testListTasksSuccess() {
        Page<TaskResponseDTO> taskPage = new PageImpl<>(Arrays.asList(sampleTaskResponseDTO));
        when(taskService.listTasks(null, 0, 10, "createdAt")).thenReturn(taskPage);

        ResponseEntity<Page<TaskResponseDTO>> response = taskController.listTasks(null, 0, 10, "createdAt");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());
        verify(taskService, times(1)).listTasks(null, 0, 10, "createdAt");
    }

    @Test
    void testListTasksWithStatusFilter() {
        Page<TaskResponseDTO> taskPage = new PageImpl<>(Arrays.asList(sampleTaskResponseDTO));
        when(taskService.listTasks(TaskStatus.PENDING, 0, 10, "createdAt")).thenReturn(taskPage);

        ResponseEntity<Page<TaskResponseDTO>> response = taskController.listTasks(TaskStatus.PENDING, 0, 10, "createdAt");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(taskService, times(1)).listTasks(TaskStatus.PENDING, 0, 10, "createdAt");
    }

    @Test
    void testUpdateTaskSuccess() {
        TaskDTO updateDTO = new TaskDTO("Updated Task", "Updated Description", TaskStatus.IN_PROGRESS, null);
        TaskResponseDTO updatedResponse = new TaskResponseDTO();
        updatedResponse.setId(1L);
        updatedResponse.setTitle("Updated Task");
        updatedResponse.setStatus(TaskStatus.IN_PROGRESS);

        when(taskService.updateTask(eq(1L), any(TaskDTO.class))).thenReturn(updatedResponse);

        ResponseEntity<TaskResponseDTO> response = taskController.updateTask(1L, updateDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Updated Task", response.getBody().getTitle());
        verify(taskService, times(1)).updateTask(eq(1L), any(TaskDTO.class));
    }

    @Test
    void testDeleteTaskSuccess() {
        doNothing().when(taskService).deleteTask(1L);

        ResponseEntity<Void> response = taskController.deleteTask(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(taskService, times(1)).deleteTask(1L);
    }
}
