
package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.UserPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.UserRequestDTO;
import com.example.TaskManagementSys.dto.response.UserResponseDTO;
import com.example.TaskManagementSys.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    private UserResponseDTO response(Long id, String name, String email) {
        return new UserResponseDTO(
                id, name, email,
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
    }

    // Create user
    @Test
    void createUser() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenReturn(response(1L, "Sarvesh", "sarvesh@mail.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sarvesh","email":"sarvesh@mail.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sarvesh"))
                .andExpect(jsonPath("$.email").value("sarvesh@mail.com"));
    }

    // Get all users
    @Test
    void getAllUsers() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(
                response(1L, "Sarvesh", "sarvesh@mail.com"),
                response(2L, "Ravi", "ravi@mail.com")
        ));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Ravi"));
    }

    // Get user by ID
    @Test
    void getUserById() throws Exception {
        when(userService.getUserById(1L))
                .thenReturn(response(1L, "Sarvesh", "sarvesh@mail.com"));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("sarvesh@mail.com"));
    }

    // Update user
    @Test
    void updateUser() throws Exception {
        when(userService.updateUser(eq(1L), any(UserRequestDTO.class)))
                .thenReturn(response(1L, "Sarvesh Kamboji", "sarvesh@mail.com"));

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sarvesh Kamboji","email":"sarvesh@mail.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sarvesh Kamboji"));
    }

    // Patch user
    @Test
    void patchUser() throws Exception {
        when(userService.patchUser(eq(1L), any(UserPatchRequestDTO.class)))
                .thenReturn(response(1L, "Sarvesh K", "sarvesh@mail.com"));

        mockMvc.perform(patch("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sarvesh K"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sarvesh K"))
                .andExpect(jsonPath("$.email").value("sarvesh@mail.com"));
    }

    // Delete user
    @Test
    void deleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}
