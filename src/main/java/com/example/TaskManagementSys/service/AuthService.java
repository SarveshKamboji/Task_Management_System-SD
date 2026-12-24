
package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.dto.request.LoginRequestDTO;
import com.example.TaskManagementSys.dto.response.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO request);
}
