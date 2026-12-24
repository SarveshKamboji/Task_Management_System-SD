package com.example.TaskManagementSys.service;
import com.example.TaskManagementSys.dto.request.UserPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.UserRequestDTO;
import com.example.TaskManagementSys.dto.response.UserResponseDTO;
import com.example.TaskManagementSys.dto.request.UserRegistrationRequestDTO;
import java.util.List;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO getUserById(Long id);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO updateUser(Long id, UserRequestDTO request);

    UserResponseDTO patchUser(Long id, UserPatchRequestDTO request);

    void deleteUser(Long id);

    UserResponseDTO registerUser(UserRegistrationRequestDTO request);
}

