
package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.*;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.model.*;
import com.example.TaskManagementSys.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TaskService taskService;

    private TaskResponseDTO response(Long id, String title, TaskStatus status) {
        return new TaskResponseDTO(
                id, title, "First draft", status, Priority.HIGH,
                LocalDate.of(2026, 12, 20),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                1L, "Sarvesh"
        );
    }

    @Test
    void testCreateTask() throws Exception {
        when(taskService.createTask(any(TaskRequestDTO.class)))
                .thenReturn(response(10L, "Write report", TaskStatus.TODO));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"title":"Write report","description":"First draft",
                         "priority":"HIGH","dueDate":"2099-12-20","userId":1}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.userName").value("Sarvesh"));
    }

    @Test
    void testGetAllTasks() throws Exception {
        when(taskService.getTasks(null, null)).thenReturn(List.of(
                response(10L, "Write report", TaskStatus.TODO),
                response(11L, "Fix bug", TaskStatus.DONE)
        ));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(taskService).getTasks(null, null);
    }

    @Test
    void testGetTasksByStatus() throws Exception {
        when(taskService.getTasks(TaskStatus.TODO, null))
                .thenReturn(List.of(response(10L, "Write report", TaskStatus.TODO)));

        mockMvc.perform(get("/api/tasks").param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).getTasks(TaskStatus.TODO, null);
    }

    @Test
    void testGetTasksByUser() throws Exception {
        when(taskService.getTasks(null, 1L))
                .thenReturn(List.of(response(10L, "Write report", TaskStatus.TODO)));

        mockMvc.perform(get("/api/tasks").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1));

        verify(taskService).getTasks(null, 1L);
    }

    @Test
    void testGetTasksByStatusAndUser() throws Exception {
        when(taskService.getTasks(TaskStatus.TODO, 1L))
                .thenReturn(List.of(response(10L, "Write report", TaskStatus.TODO)));

        mockMvc.perform(get("/api/tasks")
                        .param("status", "TODO")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Write report"));

        verify(taskService).getTasks(TaskStatus.TODO, 1L);
    }

    @Test
    void testGetTaskById() throws Exception {
        when(taskService.getTaskById(10L))
                .thenReturn(response(10L, "Write report", TaskStatus.TODO));

        mockMvc.perform(get("/api/tasks/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void testUpdateTask() throws Exception {
        when(taskService.updateTask(eq(10L), any(TaskUpdateRequestDTO.class)))
                .thenReturn(response(10L, "Write report", TaskStatus.DONE));

        mockMvc.perform(put("/api/tasks/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"title":"Write report","status":"DONE","priority":"HIGH"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void testPatchTask() throws Exception {
        when(taskService.patchTask(eq(10L), any(TaskPatchRequestDTO.class)))
                .thenReturn(response(10L, "Write report", TaskStatus.IN_PROGRESS));

        mockMvc.perform(patch("/api/tasks/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"status":"IN_PROGRESS"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void testDeleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/10"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(10L);
    }
}
