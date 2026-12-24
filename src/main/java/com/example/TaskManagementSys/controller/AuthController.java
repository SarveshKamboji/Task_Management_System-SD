
package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.LoginRequestDTO;
import com.example.TaskManagementSys.dto.response.LoginResponseDTO;
import com.example.TaskManagementSys.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
