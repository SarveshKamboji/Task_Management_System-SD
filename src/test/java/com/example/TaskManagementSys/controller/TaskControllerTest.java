package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.config.SecurityConfig;
import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskCreationResult;
import com.example.TaskManagementSys.dto.response.TaskPageResponseDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.model.Priority;
import com.example.TaskManagementSys.model.TaskStatus;
import com.example.TaskManagementSys.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TaskService taskService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private TaskResponseDTO response(Long id, String title, TaskStatus status) {
        return new TaskResponseDTO(
                id, title, "First draft", status, Priority.HIGH,
                LocalDate.of(2026, 12, 20),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                1L, "Sarvesh");
    }

    @Test
    void createsTaskWithIdempotencyKey() throws Exception {
        when(taskService.createTask(any(TaskRequestDTO.class), anyString()))
                .thenReturn(new TaskCreationResult(response(10L, "Write report", TaskStatus.TODO), true));

        mockMvc.perform(post("/api/tasks")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .header("Idempotency-Key", "bb8f41a1-479c-49bb-9d68-bcbf9b5d6e9e")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"title":"Write report","description":"First draft",
                         "priority":"HIGH","dueDate":"2099-12-20","userId":1}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void listsKeysetPagedTasks() throws Exception {
        when(taskService.getTasks(eq(TaskStatus.TODO), eq(1L), eq(20), eq("50")))
                .thenReturn(new TaskPageResponseDTO(
                        List.of(response(49L, "Write report", TaskStatus.TODO)), "49"));

        mockMvc.perform(get("/api/tasks")
                        .with(jwt())
                        .param("status", "TODO")
                        .param("userId", "1")
                        .param("after", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(49))
                .andExpect(jsonPath("$.nextCursor").value("49"));

        verify(taskService).getTasks(TaskStatus.TODO, 1L, 20, "50");
    }

    @Test
    void getsTaskById() throws Exception {
        when(taskService.getTaskById(10L)).thenReturn(response(10L, "Write report", TaskStatus.TODO));

        mockMvc.perform(get("/api/tasks/10").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void updatesWithJwtSubjectAsOwner() throws Exception {
        when(taskService.updateTask(eq(10L), any(TaskUpdateRequestDTO.class), eq(1L)))
                .thenReturn(response(10L, "Write report", TaskStatus.DONE));

        mockMvc.perform(put("/api/tasks/10")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"title":"Write report","status":"DONE","priority":"HIGH"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void patchesWithJwtSubjectAsOwner() throws Exception {
        when(taskService.patchTask(eq(10L), any(TaskPatchRequestDTO.class), eq(1L)))
                .thenReturn(response(10L, "Write report", TaskStatus.IN_PROGRESS));

        mockMvc.perform(patch("/api/tasks/10")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deletesWithJwtSubjectAsOwner() throws Exception {
        mockMvc.perform(delete("/api/tasks/10").with(jwt().jwt(token -> token.subject("1"))))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(10L, 1L);
    }

    @Test
    void rejectsMissingJwtWithJson401() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }
}
