
package com.example.TaskManagementSys.service.impl;

import com.example.TaskManagementSys.dto.request.*;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.exception.ResourceNotFoundException;
import com.example.TaskManagementSys.model.*;
import com.example.TaskManagementSys.repository.TaskRepository;
import com.example.TaskManagementSys.repository.UserRepository;
import com.example.TaskManagementSys.repository.EmailJobRepository;
import com.example.TaskManagementSys.repository.IdempotencyRecordRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    EmailJobRepository emailJobRepository;

    @Mock
    IdempotencyRecordRepository idempotencyRecordRepository;

    @Mock
    PlatformTransactionManager transactionManager;

    @InjectMocks
    TaskServiceImpl taskService;

    User owner;
    Task task;

    @BeforeEach
    void setUp() {
        owner = new User("Sarvesh", "sarvesh@mail.com");
        ReflectionTestUtils.setField(owner, "id", 1L);

        task = new Task(
                "Write report",
                "First draft",
                Priority.HIGH,
                LocalDate.of(2026, 12, 20),
                owner
        );

        ReflectionTestUtils.setField(task, "id", 10L);
        task.setStatus(TaskStatus.TODO);
    }

    // Create task
    @Test
    void createTask() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        when(taskRepository.save(any(Task.class))).thenAnswer(i -> {
            Task t = i.getArgument(0);
            ReflectionTestUtils.setField(t, "id", 10L);
            return t;
        });

        TaskRequestDTO request = new TaskRequestDTO(
                "Write report", "First draft",
                Priority.HIGH, LocalDate.of(2026, 12, 20), 1L
        );

        TaskResponseDTO result = taskService.createTask(request);

        assertEquals(10L, result.getId());
        assertEquals(TaskStatus.TODO, result.getStatus());
        assertEquals(Priority.HIGH, result.getPriority());
        assertEquals(1L, result.getUserId());
        assertEquals("Sarvesh", result.getUserName());
    }

    // Create task with invalid user
    @Test
    void createTaskWithInvalidUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        TaskRequestDTO request = new TaskRequestDTO(
                "Task", null, Priority.LOW, null, 99L
        );

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.createTask(request));

        verify(taskRepository, never()).save(any(Task.class));
    }

    // Get task by ID
    @Test
    void getTaskById() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        TaskResponseDTO result = taskService.getTaskById(10L);

        assertEquals(10L, result.getId());
        assertEquals("Write report", result.getTitle());
    }

    // Task not found
    @Test
    void getTaskByIdNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTaskById(99L));
    }

    // Get all tasks
    @Test
    void getAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<TaskResponseDTO> result = taskService.getTasks(null, null);

        assertEquals(1, result.size());
        verify(taskRepository).findAll();
    }

    // Get tasks by status
    @Test
    void getTasksByStatus() {
        when(taskRepository.findByStatus(TaskStatus.TODO))
                .thenReturn(List.of(task));

        List<TaskResponseDTO> result =
                taskService.getTasks(TaskStatus.TODO, null);

        assertEquals(1, result.size());
        verify(taskRepository).findByStatus(TaskStatus.TODO);
    }

    // Get tasks by user
    @Test
    void getTasksByUser() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.findByUserId(1L)).thenReturn(List.of(task));

        List<TaskResponseDTO> result = taskService.getTasks(null, 1L);

        assertEquals(1, result.size());
        verify(taskRepository).findByUserId(1L);
    }

    // Get tasks by user and status
    @Test
    void getTasksByUserAndStatus() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.findByUserIdAndStatus(1L, TaskStatus.DONE))
                .thenReturn(List.of());

        List<TaskResponseDTO> result =
                taskService.getTasks(TaskStatus.DONE, 1L);

        assertTrue(result.isEmpty());
        verify(taskRepository).findByUserIdAndStatus(1L, TaskStatus.DONE);
    }

    // Get tasks with invalid user
    @Test
    void getTasksWithInvalidUser() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasks(null, 99L));

        verify(taskRepository, never()).findByUserId(anyLong());
    }

    // Update task
    @Test
    void updateTask() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskUpdateRequestDTO request = new TaskUpdateRequestDTO(
                "New title", "New description",
                TaskStatus.DONE, Priority.LOW, null
        );

        TaskResponseDTO result = taskService.updateTask(10L, request);

        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals(TaskStatus.DONE, result.getStatus());
        assertEquals(Priority.LOW, result.getPriority());
    }

    // Update task that does not exist
    @Test
    void updateTaskNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        TaskUpdateRequestDTO request = new TaskUpdateRequestDTO(
                "Title", null, TaskStatus.TODO, Priority.LOW, null
        );

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTask(99L, request));
    }

    // Update task status using PATCH

    @Test
    void patchTaskWhenAllFieldsSent() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskPatchRequestDTO patch = new TaskPatchRequestDTO();
        patch.setTitle("  New title  ");
        patch.setDescription("New description");
        patch.setStatus(TaskStatus.DONE);
        patch.setPriority(Priority.LOW);
        patch.setDueDate(LocalDate.of(2026, 12, 30));

        TaskResponseDTO result = taskService.patchTask(10L, patch);

        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals(TaskStatus.DONE, result.getStatus());
        assertEquals(Priority.LOW, result.getPriority());
        assertEquals(LocalDate.of(2026, 12, 30), result.getDueDate());
    }

    @Test
    void patchTaskWhenNoFieldsSent() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponseDTO result = taskService.patchTask(10L, new TaskPatchRequestDTO());

        assertEquals("Write report", result.getTitle());
        assertEquals(TaskStatus.TODO, result.getStatus());
        assertEquals(Priority.HIGH, result.getPriority());
        assertEquals(LocalDate.of(2026, 12, 20), result.getDueDate());
    }

    // Delete task
    @Test
    void deleteTask() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        taskService.deleteTask(10L);

        verify(taskRepository).delete(task);
    }

    // Delete task that does not exist
    @Test
    void deleteTaskNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.deleteTask(99L));

        verify(taskRepository, never()).delete(any(Task.class));
    }
}
