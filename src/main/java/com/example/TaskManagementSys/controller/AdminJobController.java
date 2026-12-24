package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.response.EmailJobResponseDTO;
import com.example.TaskManagementSys.model.EmailJobStatus;
import com.example.TaskManagementSys.service.EmailJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/jobs")
public class AdminJobController {

    private final EmailJobService emailJobService;

    public AdminJobController(EmailJobService emailJobService) {
        this.emailJobService = emailJobService;
    }

    @GetMapping
    public ResponseEntity<List<EmailJobResponseDTO>> getJobs(
            @RequestParam(defaultValue = "DEAD") EmailJobStatus status) {
        return ResponseEntity.ok(emailJobService.getJobs(status));
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<EmailJobResponseDTO> retry(@PathVariable Long id) {
        return ResponseEntity.ok(emailJobService.retry(id));
    }
}
