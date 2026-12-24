package com.example.TaskManagementSys.service.impl;

import com.example.TaskManagementSys.dto.response.EmailJobResponseDTO;
import com.example.TaskManagementSys.exception.BusinessRuleException;
import com.example.TaskManagementSys.exception.ResourceNotFoundException;
import com.example.TaskManagementSys.model.EmailJob;
import com.example.TaskManagementSys.model.EmailJobStatus;
import com.example.TaskManagementSys.repository.EmailJobRepository;
import com.example.TaskManagementSys.service.EmailJobService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmailJobServiceImpl implements EmailJobService {

    private final EmailJobRepository emailJobRepository;

    public EmailJobServiceImpl(EmailJobRepository emailJobRepository) {
        this.emailJobRepository = emailJobRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmailJobResponseDTO> getJobs(EmailJobStatus status) {
        return emailJobRepository.findByStatusOrderByIdAsc(status).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public EmailJobResponseDTO retry(Long jobId) {
        EmailJob job = emailJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Email job", jobId));
        if (job.getStatus() != EmailJobStatus.DEAD) {
            throw new BusinessRuleException("Only DEAD email jobs can be retried");
        }
        job.retry();
        return toResponse(emailJobRepository.save(job));
    }

    private EmailJobResponseDTO toResponse(EmailJob job) {
        return new EmailJobResponseDTO(
                job.getId(),
                job.getTask().getId(),
                job.getRecipient(),
                job.getStatus(),
                job.getAttempts(),
                job.getNextAttemptAt(),
                job.getLastError());
    }
}
