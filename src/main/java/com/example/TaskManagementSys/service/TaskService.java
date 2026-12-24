
package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.dto.response.TaskCreationResult;
import com.example.TaskManagementSys.dto.response.TaskPageResponseDTO;
import com.example.TaskManagementSys.model.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponseDTO createTask(TaskRequestDTO request);

    TaskCreationResult createTask(TaskRequestDTO request, String idempotencyKey);

    TaskResponseDTO getTaskById(Long id);

    List<TaskResponseDTO> getTasks(TaskStatus status, Long userId);

    TaskPageResponseDTO getTasks(
            TaskStatus status, Long userId, int limit, String afterCursor);

    TaskResponseDTO updateTask(Long id, TaskUpdateRequestDTO request);

    TaskResponseDTO updateTask(
            Long id,
            TaskUpdateRequestDTO request,
            Long authenticatedUserId
    );

    TaskResponseDTO patchTask(
            Long id,
            TaskPatchRequestDTO request,
            Long authenticatedUserId
    );

    TaskResponseDTO patchTask(Long id, TaskPatchRequestDTO request);

    void deleteTask(Long id);
    void deleteTask(Long id, Long authenticatedUserId);
}
