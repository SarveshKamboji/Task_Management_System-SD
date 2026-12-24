package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.dto.response.EmailJobResponseDTO;
import com.example.TaskManagementSys.model.EmailJobStatus;

import java.util.List;

public interface EmailJobService {
    List<EmailJobResponseDTO> getJobs(EmailJobStatus status);
    EmailJobResponseDTO retry(Long jobId);
}
