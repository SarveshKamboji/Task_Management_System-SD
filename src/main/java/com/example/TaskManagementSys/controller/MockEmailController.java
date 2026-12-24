package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.EmailMessageRequestDTO;
import com.example.TaskManagementSys.service.MockEmailProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/mock")
public class MockEmailController {

    private final MockEmailProvider mockEmailProvider;

    public MockEmailController(MockEmailProvider mockEmailProvider) {
        this.mockEmailProvider = mockEmailProvider;
    }

    @PostMapping("/email")
    public ResponseEntity<Void> sendEmail(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody EmailMessageRequestDTO message) {
        try {
            mockEmailProvider.send(idempotencyKey, message);
            return ResponseEntity.noContent().build();
        } catch (MockEmailProvider.EmailProviderFailureException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage(), exception);
        }
    }
}
