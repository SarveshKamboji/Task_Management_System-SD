package com.example.TaskManagementSys.dto.response;

import com.example.TaskManagementSys.model.Priority;
import com.example.TaskManagementSys.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ResponseDtoTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 10, 10, 0);
    private static final LocalDateTime UPDATED = LocalDateTime.of(2026, 12, 11, 9, 30);

    // ---------- UserResponseDTO ----------

    @Test
    void userResponse_constructorAndGetters() {
        UserResponseDTO dto = new UserResponseDTO(1L, "Sarvesh", "sarvesh@mail.com", CREATED);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Sarvesh");
        assertThat(dto.getEmail()).isEqualTo("sarvesh@mail.com");
        assertThat(dto.getCreatedAt()).isEqualTo(CREATED);
    }

    @Test
    void userResponse_settersOverwriteValues() {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(2L);
        dto.setName("Ravi");
        dto.setEmail("ravi@mail.com");
        dto.setCreatedAt(UPDATED);

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getName()).isEqualTo("Ravi");
        assertThat(dto.getEmail()).isEqualTo("ravi@mail.com");
        assertThat(dto.getCreatedAt()).isEqualTo(UPDATED);
    }

    // ---------- TaskResponseDTO ----------

    @Test
    void taskResponse_constructorAndGetters() {
        TaskResponseDTO dto = new TaskResponseDTO(10L, "Write report", "First draft",
                TaskStatus.TODO, Priority.HIGH, LocalDate.of(2026, 12, 20),
                CREATED, UPDATED, 1L, "Sarvesh");

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getTitle()).isEqualTo("Write report");
        assertThat(dto.getDescription()).isEqualTo("First draft");
        assertThat(dto.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(dto.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(dto.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(dto.getCreatedAt()).isEqualTo(CREATED);
        assertThat(dto.getUpdatedAt()).isEqualTo(UPDATED);
        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getUserName()).isEqualTo("Sarvesh");
    }

    @Test
    void taskResponse_settersOverwriteValues() {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(11L);
        dto.setTitle("Fix bug");
        dto.setDescription("NPE");
        dto.setStatus(TaskStatus.DONE);
        dto.setPriority(Priority.LOW);
        dto.setDueDate(LocalDate.of(2026, 12, 15));
        dto.setCreatedAt(CREATED);
        dto.setUpdatedAt(UPDATED);
        dto.setUserId(2L);
        dto.setUserName("Ravi");

        assertThat(dto.getId()).isEqualTo(11L);
        assertThat(dto.getTitle()).isEqualTo("Fix bug");
        assertThat(dto.getDescription()).isEqualTo("NPE");
        assertThat(dto.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(dto.getPriority()).isEqualTo(Priority.LOW);
        assertThat(dto.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(dto.getCreatedAt()).isEqualTo(CREATED);
        assertThat(dto.getUpdatedAt()).isEqualTo(UPDATED);
        assertThat(dto.getUserId()).isEqualTo(2L);
        assertThat(dto.getUserName()).isEqualTo("Ravi");
    }

    // ---------- ErrorResponseDTO ----------

    @Test
    void errorResponse_constructorAndGetters() {
        Map<String, String> errors = Map.of("email", "Email must be a valid email address");

        ErrorResponseDTO dto = new ErrorResponseDTO(
                CREATED, 400, "Bad Request", "Validation failed", "/api/users", errors);

        assertThat(dto.getTimestamp()).isEqualTo(CREATED);
        assertThat(dto.getStatus()).isEqualTo(400);
        assertThat(dto.getError()).isEqualTo("Bad Request");
        assertThat(dto.getMessage()).isEqualTo("Validation failed");
        assertThat(dto.getPath()).isEqualTo("/api/users");
        assertThat(dto.getValidationErrors())
                .containsEntry("email", "Email must be a valid email address");
    }

    @Test
    void errorResponse_noArgConstructor_startsWithDefaults() {
        ErrorResponseDTO dto = new ErrorResponseDTO();

        assertThat(dto.getTimestamp()).isNull();
        assertThat(dto.getStatus()).isZero();
        assertThat(dto.getError()).isNull();
        assertThat(dto.getMessage()).isNull();
        assertThat(dto.getPath()).isNull();
        assertThat(dto.getValidationErrors()).isNull();
    }

    @Test
    void errorResponse_settersOverwriteValues() {
        ErrorResponseDTO dto = new ErrorResponseDTO();

        dto.setTimestamp(UPDATED);
        dto.setStatus(404);
        dto.setError("Not Found");
        dto.setMessage("User not found with id: 9");
        dto.setPath("/api/users/9");
        dto.setValidationErrors(Map.of("name", "Name is required"));

        assertThat(dto.getTimestamp()).isEqualTo(UPDATED);
        assertThat(dto.getStatus()).isEqualTo(404);
        assertThat(dto.getError()).isEqualTo("Not Found");
        assertThat(dto.getMessage()).isEqualTo("User not found with id: 9");
        assertThat(dto.getPath()).isEqualTo("/api/users/9");
        assertThat(dto.getValidationErrors()).containsEntry("name", "Name is required");
    }

    @Test
    void errorResponse_validationErrorsCanBeCleared() {
        ErrorResponseDTO dto = new ErrorResponseDTO(
                CREATED, 400, "Bad Request", "Validation failed", "/api/users",
                Map.of("name", "Name is required"));

        dto.setValidationErrors(null);

        assertThat(dto.getValidationErrors()).isNull();
    }
    @Test
    void errorResponse_exceptionAndStackTrace_areNullByDefaultAndSettable() {
        ErrorResponseDTO dto = new ErrorResponseDTO();

        assertThat(dto.getException()).isNull();
        assertThat(dto.getStackTrace()).isNull();

        dto.setException("java.lang.RuntimeException");
        dto.setStackTrace(List.of("com.example.Foo.bar(Foo.java:10)"));

        assertThat(dto.getException()).isEqualTo("java.lang.RuntimeException");
        assertThat(dto.getStackTrace()).containsExactly("com.example.Foo.bar(Foo.java:10)");
    }
}