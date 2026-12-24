
package com.example.TaskManagementSys.integration;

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
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Create user and retrieve users
    @Test
    void createUserAndRetrieveIt() throws Exception {

        mockMvc.perform(post("/api/users").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "Integration User",
                            "email": "integration@example.com"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name")
                        .value("Integration User"))
                .andExpect(jsonPath("$.email")
                        .value("integration@example.com"));

        mockMvc.perform(get("/api/users").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Integration User"));
    }

    // Test 2: Duplicate email
    @Test
    void createUserWithDuplicateEmail() throws Exception {

        String request = """
                {
                    "name": "First User",
                    "email": "duplicate@example.com"
                }
                """;

        mockMvc.perform(post("/api/users").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "Second User",
                            "email": "DUPLICATE@example.com"
                        }
                        """))
                .andExpect(status().isConflict());
    }

    // Test 3: Invalid email
    @Test
    void createUserWithInvalidEmail() throws Exception {

        mockMvc.perform(post("/api/users").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "Invalid User",
                            "email": "invalid-email"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    // Test 4: Retrieve non-existing user
    @Test
    void getNonExistingUser() throws Exception {

        mockMvc.perform(get("/api/users/999999").with(jwt()))
                .andExpect(status().isNotFound());
    }
}
