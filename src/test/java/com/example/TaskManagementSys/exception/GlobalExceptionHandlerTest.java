
package com.example.TaskManagementSys.exception;

import com.example.TaskManagementSys.controller.*;
import com.example.TaskManagementSys.service.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({UserController.class, TaskController.class})
@TestPropertySource(properties = "app.show-stack-trace=false")
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    @MockitoBean
    TaskService taskService;

    // Resource not found - 404
    @Test
    void resourceNotFound() throws Exception {
        when(userService.getUserById(99L))
                .thenThrow(new ResourceNotFoundException("User", 99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/users/99"))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    // Duplicate resource - 409
    @Test
    void duplicateResource() throws Exception {
        when(userService.createUser(any()))
                .thenThrow(new DuplicateResourceException(
                        "User already exists with email: a@mail.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"A","email":"a@mail.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("User already exists with email: a@mail.com"));
    }

    // Business rule violation - 422
    @Test
    void businessRuleViolation() throws Exception {
        doThrow(new BusinessRuleException(
                "Cannot delete user 1 because they still have tasks"))
                .when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message")
                        .value(containsString("still have tasks")));
    }

    // Invalid request body - 400
    @Test
    void invalidBody() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"abc"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.name")
                        .value("Name is required"))
                .andExpect(jsonPath("$.validationErrors.email")
                        .value("Email must be a valid email address"));
    }

    // Malformed JSON - 400
    @Test
    void malformedJson() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Malformed JSON request or invalid field value"));
    }

    // Invalid enum - 400
    @Test
    void invalidEnumInBody() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"X","priority":"URGENT","userId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Malformed JSON request or invalid field value"));
    }

    // Invalid path variable - 400
    @Test
    void nonNumericPathVariable() throws Exception {
        mockMvc.perform(get("/api/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(containsString("abc")));
    }

    // Invalid query parameter - 400
    @Test
    void invalidStatusQueryParam() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "FINISHED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(containsString("FINISHED")));
    }

    // Database constraint violation - 409
    @Test
    void dataIntegrityViolation() throws Exception {
        when(userService.getAllUsers())
                .thenThrow(new DataIntegrityViolationException("constraint"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Operation violates a data constraint"));
    }

    // Unexpected exception - 500
    @Test
    void unexpectedException() throws Exception {
        when(userService.getAllUsers())
                .thenThrow(new RuntimeException("secret internal detail"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message")
                        .value("Something went wrong. Please try again later."));
    }
}
