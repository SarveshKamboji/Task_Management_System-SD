
package com.example.TaskManagementSys.exception;

import com.example.TaskManagementSys.controller.UserController;
import com.example.TaskManagementSys.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@TestPropertySource(properties = "app.show-stack-trace=true")
class GlobalExceptionHandlerStackTraceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void testNotFoundStackTrace() throws Exception {

        when(userService.getUserById(99L)).thenAnswer(invocation -> {
            throw new ResourceNotFoundException("User", 99L);
        });

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.exception")
                        .value("com.example.TaskManagementSys.exception.ResourceNotFoundException"))
                .andExpect(jsonPath("$.stackTrace").isArray())
                .andExpect(jsonPath("$.stackTrace.length()").isNumber());
    }

    @Test
    void testServerErrorStackTrace() throws Exception {

        when(userService.getAllUsers()).thenAnswer(invocation -> {
            throw new RuntimeException("boom");
        });

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.exception")
                        .value("java.lang.RuntimeException"))
                .andExpect(jsonPath("$.stackTrace").isArray());
    }
}
