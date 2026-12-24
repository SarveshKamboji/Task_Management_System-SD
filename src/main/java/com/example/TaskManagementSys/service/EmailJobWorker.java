package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.model.EmailJob;
import com.example.TaskManagementSys.model.EmailJobStatus;
import com.example.TaskManagementSys.repository.EmailJobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "email.worker.enabled", havingValue = "true", matchIfMissing = true)
public class EmailJobWorker {

    private static final Logger log = LoggerFactory.getLogger(EmailJobWorker.class);

    private final EmailJobRepository emailJobRepository;
    private final EmailProviderClient emailProviderClient;

    public EmailJobWorker(
            EmailJobRepository emailJobRepository,
            EmailProviderClient emailProviderClient) {
        this.emailJobRepository = emailJobRepository;
        this.emailProviderClient = emailProviderClient;
    }

    @Scheduled(fixedDelayString = "${email.worker.fixed-delay-ms:1000}")
    @Transactional
    public void processPendingJobs() {
        List<EmailJob> jobs = emailJobRepository
                .findByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
                        EmailJobStatus.PENDING,
                        LocalDateTime.now(),
                        PageRequest.of(0, 10));

        for (EmailJob job : jobs) {
            try {
                emailProviderClient.send(job);
                job.markDone();
                log.info("Email job {} completed", job.getId());
            } catch (RuntimeException exception) {
                job.recordFailure(exception.getMessage());
                log.warn("Email job {} failed (attempt {}): {}",
                        job.getId(), job.getAttempts(), exception.getMessage());
            }
        }
    }
}
