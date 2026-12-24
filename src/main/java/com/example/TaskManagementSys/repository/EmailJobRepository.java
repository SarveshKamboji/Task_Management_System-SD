package com.example.TaskManagementSys.repository;

import com.example.TaskManagementSys.model.EmailJob;
import com.example.TaskManagementSys.model.EmailJobStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {

    List<EmailJob> findByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            EmailJobStatus status, LocalDateTime now, Pageable pageable);

    List<EmailJob> findByStatusOrderByIdAsc(EmailJobStatus status);
}
