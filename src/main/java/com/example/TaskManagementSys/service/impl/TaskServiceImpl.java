package com.example.TaskManagementSys.service.impl;
import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.exception.ResourceNotFoundException;
import com.example.TaskManagementSys.model.Task;
import com.example.TaskManagementSys.model.TaskStatus;
import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.TaskRepository;
import com.example.TaskManagementSys.repository.UserRepository;
import com.example.TaskManagementSys.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }
    @Override
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Task task = new Task(
                request.getTitle().trim(),
                request.getDescription(),
                request.getPriority(),
                request.getDueDate(),
                user
        );

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return toResponse(findTaskOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasks(TaskStatus status, Long userId) {
        List<Task> tasks;

        if (userId != null) {
            // 404 for an unknown user is clearer than silently returning an empty list
            if (!userRepository.existsById(userId)) {
                throw new ResourceNotFoundException("User", userId);
            }
            tasks = (status != null)
                    ? taskRepository.findByUserIdAndStatus(userId, status)
                    : taskRepository.findByUserId(userId);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else {
            tasks = taskRepository.findAll();
        }

        return tasks.stream().map(this::toResponse).toList();
    }

    @Override
    public TaskResponseDTO updateTask(Long id, TaskUpdateRequestDTO request) {
        Task task = findTaskOrThrow(id);

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        return toResponse(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
    }

    @Override
    public TaskResponseDTO patchTask(Long id, TaskPatchRequestDTO request) {
        Task task = findTaskOrThrow(id);

        if (request.getTitle() != null)       task.setTitle(request.getTitle().trim());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null)      task.setStatus(request.getStatus());
        if (request.getPriority() != null)    task.setPriority(request.getPriority());
        if (request.getDueDate() != null)     task.setDueDate(request.getDueDate());

        return toResponse(taskRepository.save(task));
    }

    // ---------- helpers ----------

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private TaskResponseDTO toResponse(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getUser().getId(),
                task.getUser().getName()
        );
    }

}
