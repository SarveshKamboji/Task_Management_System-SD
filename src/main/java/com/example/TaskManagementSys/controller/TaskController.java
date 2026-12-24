
package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.dto.response.TaskCreationResult;
import com.example.TaskManagementSys.dto.response.TaskPageResponseDTO;
import com.example.TaskManagementSys.model.TaskStatus;
import com.example.TaskManagementSys.service.TaskService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        TaskCreationResult result = taskService.createTask(request, idempotencyKey);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.task());
    }

    @GetMapping
    public ResponseEntity<TaskPageResponseDTO> getTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false, name = "after") String afterCursor) {

        return ResponseEntity.ok(taskService.getTasks(status, userId, limit, afterCursor));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id) {

        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(taskService.updateTask(id, request, userId(jwt)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> patchTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskPatchRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(taskService.patchTask(id, request, userId(jwt)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        taskService.deleteTask(id, userId(jwt));

        return ResponseEntity.noContent().build();
    }

    private Long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("JWT subject must be a numeric user id");
        }
    }
}
