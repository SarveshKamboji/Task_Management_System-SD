package com.example.TaskManagementSys.service;
import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.model.TaskStatus;

import java.util.List;

public interface TaskService {
    TaskResponseDTO createTask(TaskRequestDTO request);

    TaskResponseDTO getTaskById(Long id);

    // Both filters are optional: status, userId, both, or neither
    List<TaskResponseDTO> getTasks(TaskStatus status, Long userId);

    TaskResponseDTO updateTask(Long id, TaskUpdateRequestDTO request);

    TaskResponseDTO patchTask(Long id, TaskPatchRequestDTO request);

    void deleteTask(Long id);
}
