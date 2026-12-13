package com.example.TaskManagementSys.dto.request;

import com.example.TaskManagementSys.model.Priority;
import com.example.TaskManagementSys.model.TaskStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TaskPatchRequestDTO {

    @Size(max = 100, message = "Title must be at most 100 characters")
    @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
    private String title;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    private TaskStatus status;

    private Priority priority;

    private LocalDate dueDate;

    public TaskPatchRequestDTO() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}