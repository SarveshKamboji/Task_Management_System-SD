package com.example.TaskManagementSys.dto.response;

import com.example.TaskManagementSys.model.EmailJobStatus;

import java.time.LocalDateTime;

public record EmailJobResponseDTO(
        Long id,
        Long taskId,
        String recipient,
        EmailJobStatus status,
        int attempts,
        LocalDateTime nextAttemptAt,
        String lastError) {
}
