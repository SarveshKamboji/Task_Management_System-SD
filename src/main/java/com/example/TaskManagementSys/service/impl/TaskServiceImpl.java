package com.example.TaskManagementSys.service.impl;
import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.dto.response.TaskCreationResult;
import com.example.TaskManagementSys.dto.response.TaskPageResponseDTO;
import com.example.TaskManagementSys.exception.BusinessRuleException;
import com.example.TaskManagementSys.exception.ResourceNotFoundException;
import com.example.TaskManagementSys.model.EmailJob;
import com.example.TaskManagementSys.model.IdempotencyRecord;
import com.example.TaskManagementSys.model.Task;
import com.example.TaskManagementSys.model.TaskStatus;
import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.EmailJobRepository;
import com.example.TaskManagementSys.repository.IdempotencyRecordRepository;
import com.example.TaskManagementSys.repository.TaskRepository;
import com.example.TaskManagementSys.repository.UserRepository;
import com.example.TaskManagementSys.service.TaskService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final EmailJobRepository emailJobRepository;
    private final TransactionTemplate transactionTemplate;
    private final ConcurrentMap<String, ReentrantLock> idempotencyLocks = new ConcurrentHashMap<>();

    public TaskServiceImpl(
            TaskRepository taskRepository,
            UserRepository userRepository,
            IdempotencyRecordRepository idempotencyRecordRepository,
            EmailJobRepository emailJobRepository,
            PlatformTransactionManager transactionManager) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.emailJobRepository = emailJobRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        return toResponse(createTaskAndJob(request));
    }

    @Override
    public TaskCreationResult createTask(TaskRequestDTO request, String idempotencyKey) {
        validateIdempotencyKey(idempotencyKey);
        String normalizedKey = idempotencyKey.trim();
        ReentrantLock lock = idempotencyLocks.computeIfAbsent(normalizedKey, ignored -> new ReentrantLock());

        lock.lock();
        try {
            try {
                return transactionTemplate.execute(status -> createIdempotently(request, normalizedKey));
            } catch (DataIntegrityViolationException exception) {
                return transactionTemplate.execute(status -> existingResult(normalizedKey, requestHash(request)));
            }
        } finally {
            lock.unlock();
            if (!lock.hasQueuedThreads()) {
                idempotencyLocks.remove(normalizedKey, lock);
            }
        }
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
    @Transactional(readOnly = true)
    public TaskPageResponseDTO getTasks(
            TaskStatus status, Long userId, int limit, String afterCursor) {

        if (userId != null && !userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }

        Long afterId = parseCursor(afterCursor);
        int cappedLimit = Math.min(Math.max(limit, 1), 100);
        List<Task> results = taskRepository.findPage(
                status, userId, afterId, PageRequest.of(0, cappedLimit + 1));

        boolean hasMore = results.size() > cappedLimit;
        List<Task> page = hasMore
                ? new ArrayList<>(results.subList(0, cappedLimit))
                : results;
        String nextCursor = hasMore
                ? String.valueOf(page.getLast().getId())
                : null;

        return new TaskPageResponseDTO(
                page.stream().map(this::toResponse).toList(), nextCursor);
    }

    @Override
    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskUpdateRequestDTO request) {
        Task task = findTaskOrThrow(id);
        return updateTask(id, request, task.getUser().getId());
    }

    @Override
    public TaskResponseDTO updateTask(
            Long id,
            TaskUpdateRequestDTO request,
            Long authenticatedUserId) {

        Task task = findTaskOrThrow(id);
        checkTaskOwnership(task, authenticatedUserId);

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        deleteTask(id, task.getUser().getId());
    }

    @Override
    @Transactional
    public void deleteTask(Long id, Long authenticatedUserId) {

        Task task = findTaskOrThrow(id);
        checkTaskOwnership(task, authenticatedUserId);

        taskRepository.delete(task);
    }

    @Override
    @Transactional
    public TaskResponseDTO patchTask(Long id, TaskPatchRequestDTO request) {
        Task task = findTaskOrThrow(id);
        return patchTask(id, request, task.getUser().getId());
    }

    @Override
    @Transactional
    public TaskResponseDTO patchTask(
            Long id,
            TaskPatchRequestDTO request,
            Long authenticatedUserId) {

        Task task = findTaskOrThrow(id);
        checkTaskOwnership(task, authenticatedUserId);

        if (request.getTitle() != null)
            task.setTitle(request.getTitle().trim());

        if (request.getDescription() != null)
            task.setDescription(request.getDescription());

        if (request.getStatus() != null)
            task.setStatus(request.getStatus());

        if (request.getPriority() != null)
            task.setPriority(request.getPriority());

        if (request.getDueDate() != null)
            task.setDueDate(request.getDueDate());

        return toResponse(taskRepository.save(task));
    }

    // ---------- helpers ----------

    private TaskCreationResult createIdempotently(TaskRequestDTO request, String key) {
        String hash = requestHash(request);
        IdempotencyRecord existing = idempotencyRecordRepository
                .findByIdempotencyKey(key)
                .orElse(null);

        if (existing != null) {
            if (!existing.getRequestHash().equals(hash)) {
                throw new BusinessRuleException(
                        "Idempotency-Key was already used with a different request body");
            }
            if (existing.getCreatedAt().isAfter(LocalDateTime.now().minusHours(24))) {
                return new TaskCreationResult(toResponse(existing.getTask()), false);
            }
            idempotencyRecordRepository.delete(existing);
            idempotencyRecordRepository.flush();
        }

        Task task = createTaskAndJob(request);
        idempotencyRecordRepository.saveAndFlush(new IdempotencyRecord(key, hash, task));
        return new TaskCreationResult(toResponse(task), true);
    }

    private TaskCreationResult existingResult(String key, String hash) {
        IdempotencyRecord record = idempotencyRecordRepository.findByIdempotencyKey(key)
                .orElseThrow(() -> new IllegalStateException("Idempotency key conflict could not be resolved"));
        return resultFromRecord(record, hash);
    }

    private TaskCreationResult resultFromRecord(IdempotencyRecord record, String hash) {
        if (!record.getRequestHash().equals(hash)) {
            throw new BusinessRuleException("Idempotency-Key was already used with a different request body");
        }
        return new TaskCreationResult(toResponse(record.getTask()), false);
    }

    private Task createTaskAndJob(TaskRequestDTO request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Task task = taskRepository.save(new Task(
                request.getTitle().trim(),
                request.getDescription(),
                request.getPriority(),
                request.getDueDate(),
                user));
        emailJobRepository.save(new EmailJob(task, user.getEmail()));
        return task;
    }

    private void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessRuleException("Idempotency-Key header is required");
        }
        try {
            UUID.fromString(idempotencyKey.trim());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleException("Idempotency-Key must be a UUID");
        }
    }

    private String requestHash(TaskRequestDTO request) {
        String canonical = String.join("\u0000",
                nullToEmpty(request.getTitle()),
                nullToEmpty(request.getDescription()),
                String.valueOf(request.getPriority()),
                String.valueOf(request.getDueDate()),
                String.valueOf(request.getUserId()));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private Long parseCursor(String afterCursor) {
        if (afterCursor == null || afterCursor.isBlank()) {
            return null;
        }
        try {
            long value = Long.parseLong(afterCursor);
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new BusinessRuleException("after must be a positive task id cursor");
        }
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private void checkTaskOwnership(Task task, Long authenticatedUserId) {

        if (!task.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this task"
            );
        }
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
