package com.inter.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inter.todo.dto.TaskDTO;
import com.inter.todo.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateTaskSuccess() throws Exception {
        TaskDTO taskDTO = new TaskDTO("Nova Tarefa", "Descrição da tarefa", TaskStatus.PENDING, null);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Nova Tarefa"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testCreateTaskWithoutTitle() throws Exception {
        TaskDTO taskDTO = new TaskDTO("", "Descrição", TaskStatus.PENDING, null);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testGetTaskSuccess() throws Exception {
        // Criar uma tarefa primeiro
        TaskDTO taskDTO = new TaskDTO("Tarefa para Buscar", "Descrição", TaskStatus.PENDING, null);
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        Long taskId = objectMapper.readTree(responseBody).get("id").asLong();

        // Buscar a tarefa criada
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Tarefa para Buscar"));
    }

    @Test
    void testGetTaskNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testListTasksSuccess() throws Exception {
        // Criar algumas tarefas
        TaskDTO taskDTO1 = new TaskDTO("Tarefa 1", "Descrição 1", TaskStatus.PENDING, null);
        TaskDTO taskDTO2 = new TaskDTO("Tarefa 2", "Descrição 2", TaskStatus.IN_PROGRESS, null);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO2)))
                .andExpect(status().isCreated());

        // Listar todas as tarefas
        mockMvc.perform(get("/api/tasks?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void testListTasksWithStatusFilter() throws Exception {
        // Criar tarefas com diferentes status
        TaskDTO pendingTask = new TaskDTO("Tarefa Pendente", "Desc", TaskStatus.PENDING, null);
        TaskDTO completedTask = new TaskDTO("Tarefa Concluída", "Desc", TaskStatus.COMPLETED, null);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pendingTask)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(completedTask)))
                .andExpect(status().isCreated());

        // Filtrar por status PENDING
        mockMvc.perform(get("/api/tasks?status=PENDING&page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].status").value(hasItem("PENDING")));
    }

    @Test
    void testListTasksWithPagination() throws Exception {
        mockMvc.perform(get("/api/tasks?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(5));
    }

    @Test
    void testUpdateTaskSuccess() throws Exception {
        // Criar uma tarefa
        TaskDTO taskDTO = new TaskDTO("Tarefa Original", "Descrição original", TaskStatus.PENDING, null);
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        Long taskId = objectMapper.readTree(responseBody).get("id").asLong();

        // Atualizar a tarefa
        TaskDTO updateDTO = new TaskDTO("Tarefa Atualizada", "Nova descrição", TaskStatus.IN_PROGRESS, null);
        mockMvc.perform(put("/api/tasks/" + taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tarefa Atualizada"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void testUpdateTaskNotFound() throws Exception {
        TaskDTO updateDTO = new TaskDTO("Tarefa", "Descrição", TaskStatus.PENDING, null);

        mockMvc.perform(put("/api/tasks/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteTaskSuccess() throws Exception {
        // Criar uma tarefa
        TaskDTO taskDTO = new TaskDTO("Tarefa para Deletar", "Descrição", TaskStatus.PENDING, null);
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        Long taskId = objectMapper.readTree(responseBody).get("id").asLong();

        // Deletar a tarefa
        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());

        // Verificar que foi deletada
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteTaskNotFound() throws Exception {
        mockMvc.perform(delete("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateTaskWithAllFields() throws Exception {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(7);
        TaskDTO taskDTO = new TaskDTO("Tarefa Completa", "Descrição completa", TaskStatus.IN_PROGRESS, futureDate);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Tarefa Completa"))
                .andExpect(jsonPath("$.description").value("Descrição completa"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.dueDate").isNotEmpty());
    }
}
