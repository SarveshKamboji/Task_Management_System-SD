
package com.example.TaskManagementSys.dto.request;

import com.example.TaskManagementSys.model.Priority;
import com.example.TaskManagementSys.model.TaskStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RequestDtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> invalidFields(Object dto) {
        return validator.validate(dto).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void testTaskRequestDTO() {
        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Report");
        dto.setDescription("Draft");
        dto.setPriority(Priority.HIGH);
        dto.setDueDate(LocalDate.now().plusDays(1));
        dto.setUserId(1L);

        assertEquals("Report", dto.getTitle());
        assertEquals("Draft", dto.getDescription());
        assertEquals(Priority.HIGH, dto.getPriority());
        assertEquals(1L, dto.getUserId());
    }
    // UserRequestDTO

    @Test
    void testValidUser() {
        assertTrue(invalidFields(
                new UserRequestDTO("Sarvesh", "sarvesh@mail.com")).isEmpty());
    }

    @Test
    void testInvalidUser() {
        assertEquals(Set.of("name", "email"),
                invalidFields(new UserRequestDTO("", "abc")));
    }

    @Test
    void testNullUserFields() {
        assertEquals(Set.of("name", "email"),
                invalidFields(new UserRequestDTO(null, null)));
    }

    @Test
    void testLongUserName() {
        assertTrue(invalidFields(
                new UserRequestDTO("a".repeat(101), "a@mail.com"))
                .contains("name"));
    }

    @Test
    void testLongEmail() {
        assertTrue(invalidFields(
                new UserRequestDTO("A", "a".repeat(250) + "@mail.com"))
                .contains("email"));
    }

    @Test
    void testUserGettersAndSetters() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Ravi");
        dto.setEmail("ravi@mail.com");

        assertEquals("Ravi", dto.getName());
        assertEquals("ravi@mail.com", dto.getEmail());
    }

    // TaskRequestDTO

    private TaskRequestDTO validTask() {
        return new TaskRequestDTO("Write report", "First draft",
                Priority.HIGH, LocalDate.now().plusDays(1), 1L);
    }

    @Test
    void testValidTask() {
        assertTrue(invalidFields(validTask()).isEmpty());
    }

    @Test
    void testTodayDueDate() {
        TaskRequestDTO dto = validTask();
        dto.setDueDate(LocalDate.now());

        assertTrue(invalidFields(dto).isEmpty());
    }

    @Test
    void testOptionalTaskFields() {
        TaskRequestDTO dto = new TaskRequestDTO(
                "Title", null, Priority.LOW, null, 1L);

        assertTrue(invalidFields(dto).isEmpty());
    }

    @Test
    void testBlankTaskTitle() {
        TaskRequestDTO dto = validTask();
        dto.setTitle("   ");

        assertTrue(invalidFields(dto).contains("title"));
    }

    @Test
    void testMissingTaskFields() {
        TaskRequestDTO dto = validTask();
        dto.setPriority(null);
        dto.setUserId(null);

        assertEquals(Set.of("priority", "userId"), invalidFields(dto));
    }

    @Test
    void testPastDueDate() {
        TaskRequestDTO dto = validTask();
        dto.setDueDate(LocalDate.now().minusDays(1));

        assertTrue(invalidFields(dto).contains("dueDate"));
    }

    @Test
    void testLongTaskFields() {
        TaskRequestDTO dto = validTask();
        dto.setTitle("t".repeat(101));
        dto.setDescription("d".repeat(501));

        assertEquals(Set.of("title", "description"), invalidFields(dto));
    }

    @Test
    void testTaskGetters() {
        TaskRequestDTO dto = validTask();

        assertEquals("Write report", dto.getTitle());
        assertEquals("First draft", dto.getDescription());
        assertEquals(Priority.HIGH, dto.getPriority());
        assertEquals(1L, dto.getUserId());
        assertEquals(LocalDate.now().plusDays(1), dto.getDueDate());
    }

    // TaskUpdateRequestDTO

    @Test
    void testValidTaskUpdate() {
        TaskUpdateRequestDTO dto = new TaskUpdateRequestDTO(
                "Title", null, TaskStatus.DONE, Priority.LOW, null);

        assertTrue(invalidFields(dto).isEmpty());
    }

    @Test
    void testPastDueDateInUpdate() {
        TaskUpdateRequestDTO dto = new TaskUpdateRequestDTO(
                "Title", null, TaskStatus.DONE, Priority.LOW,
                LocalDate.of(2020, 1, 1));

        assertTrue(invalidFields(dto).isEmpty());
    }

    @Test
    void testMissingUpdateFields() {
        TaskUpdateRequestDTO dto = new TaskUpdateRequestDTO(
                "", null, null, null, null);

        assertEquals(Set.of("title", "status", "priority"),
                invalidFields(dto));
    }

    @Test
    void testUpdateGettersAndSetters() {
        TaskUpdateRequestDTO dto = new TaskUpdateRequestDTO();

        dto.setTitle("T");
        dto.setDescription("D");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setPriority(Priority.MEDIUM);
        dto.setDueDate(LocalDate.of(2026, 12, 30));

        assertEquals("T", dto.getTitle());
        assertEquals("D", dto.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, dto.getStatus());
        assertEquals(Priority.MEDIUM, dto.getPriority());
        assertEquals(LocalDate.of(2026, 12, 30), dto.getDueDate());
    }

    // UserPatchRequestDTO

    @Test
    void testEmptyUserPatch() {
        assertTrue(invalidFields(new UserPatchRequestDTO()).isEmpty());
    }

    @Test
    void testValidUserPatch() {
        UserPatchRequestDTO dto = new UserPatchRequestDTO();
        dto.setName("Sarvesh K");

        assertTrue(invalidFields(dto).isEmpty());
        assertEquals("Sarvesh K", dto.getName());
    }

    @Test
    void testInvalidUserPatch() {
        UserPatchRequestDTO dto = new UserPatchRequestDTO();
        dto.setName("   ");
        dto.setEmail("abc");

        assertEquals(Set.of("name", "email"), invalidFields(dto));
    }

    @Test
    void testBlankPatchEmail() {
        UserPatchRequestDTO dto = new UserPatchRequestDTO();
        dto.setEmail("   ");

        assertTrue(invalidFields(dto).contains("email"));
    }

    // TaskPatchRequestDTO

    @Test
    void testEmptyTaskPatch() {
        assertTrue(invalidFields(new TaskPatchRequestDTO()).isEmpty());
    }

    @Test
    void testValidTaskPatch() {
        TaskPatchRequestDTO dto = new TaskPatchRequestDTO();

        dto.setTitle("New title");
        dto.setDescription("New description");
        dto.setStatus(TaskStatus.DONE);
        dto.setPriority(Priority.LOW);
        dto.setDueDate(LocalDate.of(2026, 12, 30));

        assertTrue(invalidFields(dto).isEmpty());
        assertEquals("New title", dto.getTitle());
        assertEquals("New description", dto.getDescription());
        assertEquals(TaskStatus.DONE, dto.getStatus());
        assertEquals(Priority.LOW, dto.getPriority());
        assertEquals(LocalDate.of(2026, 12, 30), dto.getDueDate());
    }

    @Test
    void testInvalidTaskPatch() {
        TaskPatchRequestDTO dto = new TaskPatchRequestDTO();
        dto.setTitle("   ");
        dto.setDescription("d".repeat(501));

        assertEquals(Set.of("title", "description"), invalidFields(dto));
    }
}
