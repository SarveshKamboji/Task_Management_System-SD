package com.example.TaskManagementSys.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TaskTest {

    private User owner;
    private Task task;

    @BeforeEach
    void setUp() {
        owner = new User("Sarvesh", "sarvesh@mail.com");
        task = new Task("Write report", "First draft", Priority.HIGH, LocalDate.of(2026, 12, 20), owner);
    }

    @Test
    void constructor_storesFieldsAndDefaultsStatusToTodo() {
        assertThat(task.getTitle()).isEqualTo("Write report");
        assertThat(task.getDescription()).isEqualTo("First draft");
        assertThat(task.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(task.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(task.getUser()).isSameAs(owner);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(task.getId()).isNull();
    }

    @Test
    void onCreate_setsCreatedAtAndUpdatedAtToTheSameMoment() {
        task.onCreate();

        assertThat(task.getCreatedAt()).isNotNull();
        assertThat(task.getUpdatedAt()).isEqualTo(task.getCreatedAt());
    }

    @Test
    void onUpdate_refreshesUpdatedAtButNotCreatedAt() {
        task.onCreate();
        LocalDateTime created = task.getCreatedAt();
        ReflectionTestUtils.setField(task, "updatedAt", LocalDateTime.of(2020, 1, 1, 0, 0));

        task.onUpdate();

        assertThat(task.getUpdatedAt()).isAfter(LocalDateTime.of(2020, 1, 1, 0, 0));
        assertThat(task.getCreatedAt()).isEqualTo(created);
    }

    @Test
    void setters_changeEditableFields() {
        task.setTitle("New title");
        task.setDescription("New description");
        task.setStatus(TaskStatus.DONE);
        task.setPriority(Priority.LOW);
        task.setDueDate(LocalDate.of(2026, 12, 30));

        assertThat(task.getTitle()).isEqualTo("New title");
        assertThat(task.getDescription()).isEqualTo("New description");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(task.getPriority()).isEqualTo(Priority.LOW);
        assertThat(task.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 30));
    }
}