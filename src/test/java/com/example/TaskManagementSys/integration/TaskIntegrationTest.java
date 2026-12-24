
package com.example.TaskManagementSys.integration;

import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // Test 1: Create Task and retrieve it from database
    @Test
    void createTaskAndRetrieveIt() throws Exception {

        User user = userRepository.saveAndFlush(
                new User("Test User", "tasktest@example.com")
        );

        mockMvc.perform(post("/api/tasks")
                        .with(jwt().jwt(token -> token.subject(user.getId().toString())))
                        .header("Idempotency-Key", "9f8c35f9-0b9f-4a50-bf11-46a559e7461f")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Integration Testing",
                            "description": "Testing complete application flow",
                            "priority": "HIGH",
                            "dueDate": "2099-12-20",
                            "userId": %d
                        }
                        """.formatted(user.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title")
                        .value("Integration Testing"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.userName").value("Test User"));

        // Verify that the task can be retrieved from the database
        mockMvc.perform(get("/api/tasks").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title")
                        .value("Integration Testing"));
    }

    // Test 2: Creating task with invalid user ID
    @Test
    void createTaskWithInvalidUserId() throws Exception {

        mockMvc.perform(post("/api/tasks")
                        .with(jwt())
                        .header("Idempotency-Key", "5dc48240-36e4-4647-9294-53d10b5d706f")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Invalid User Task",
                            "description": "Testing invalid user",
                            "priority": "HIGH",
                            "userId": 999999
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    // Test 3: Creating task with invalid request
    @Test
    void createTaskWithMissingTitle() throws Exception {

        User user = userRepository.saveAndFlush(
                new User("Test User", "invalidtask@example.com")
        );

        mockMvc.perform(post("/api/tasks")
                        .with(jwt().jwt(token -> token.subject(user.getId().toString())))
                        .header("Idempotency-Key", "5d974bd0-1a41-4c39-bdd1-2055b06d27e2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "description": "Missing title",
                            "priority": "HIGH",
                            "userId": %d
                        }
                        """.formatted(user.getId())))
                .andExpect(status().isBadRequest());
    }

    // Test 4: Retrieve non-existing task
    @Test
    void getNonExistingTask() throws Exception {

        mockMvc.perform(get("/api/tasks/999999").with(jwt()))
                .andExpect(status().isNotFound());
    }
}
