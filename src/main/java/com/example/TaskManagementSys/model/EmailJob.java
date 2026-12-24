package com.example.TaskManagementSys.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_jobs", indexes = {
        @Index(name = "idx_email_jobs_due", columnList = "status,next_attempt_at")
})
public class EmailJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(nullable = false, length = 255)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmailJobStatus status = EmailJobStatus.PENDING;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private LocalDateTime nextAttemptAt;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected EmailJob() {
    }

    public EmailJob(Task task, String recipient) {
        this.task = task;
        this.recipient = recipient;
        this.nextAttemptAt = LocalDateTime.now();
    }

    @jakarta.persistence.PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (nextAttemptAt == null) {
            nextAttemptAt = createdAt;
        }
    }

    @jakarta.persistence.PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Task getTask() { return task; }
    public String getRecipient() { return recipient; }
    public EmailJobStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public LocalDateTime getNextAttemptAt() { return nextAttemptAt; }
    public String getLastError() { return lastError; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void markDone() {
        status = EmailJobStatus.DONE;
        lastError = null;
    }

    public void recordFailure(String error) {
        attempts++;
        lastError = error;
        if (attempts >= 5) {
            status = EmailJobStatus.DEAD;
            return;
        }
        nextAttemptAt = LocalDateTime.now().plusSeconds(1L << attempts);
    }

    public void retry() {
        status = EmailJobStatus.PENDING;
        attempts = 0;
        lastError = null;
        nextAttemptAt = LocalDateTime.now();
    }
}
