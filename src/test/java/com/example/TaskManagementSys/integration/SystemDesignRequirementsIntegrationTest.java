package com.example.TaskManagementSys.integration;

import com.example.TaskManagementSys.model.Priority;
import com.example.TaskManagementSys.model.Task;
import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.EmailJobRepository;
import com.example.TaskManagementSys.repository.TaskRepository;
import com.example.TaskManagementSys.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SystemDesignRequirementsIntegrationTest {

    private static final Pattern TOKEN = Pattern.compile("\\\"accessToken\\\":\\\"([^\\\"]+)\\\"");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EmailJobRepository emailJobRepository;

    @Test
    void sameIdempotencyKeyCreatesOneTaskAndOneOutboxJob() throws Exception {
        User user = userRepository.saveAndFlush(new User("Assignee", "assignee@example.com"));
        String key = "5aaa3454-5e2d-4a84-a5a8-c1a4879e10f9";
        String body = taskBody("Idempotent task", user.getId());

        MvcResult first = mockMvc.perform(post("/api/tasks")
                        .with(jwt())
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        Long taskId = taskRepository.findAll().getFirst().getId();

        mockMvc.perform(post("/api/tasks")
                        .with(jwt())
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId));

        mockMvc.perform(post("/api/tasks")
                        .with(jwt())
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody("Different body", user.getId())))
                .andExpect(status().isUnprocessableEntity());

        assertEquals(1, taskRepository.count());
        assertEquals(1, emailJobRepository.count());
        assertEquals(taskId.longValue(), taskIdFrom(first));
    }

    @Test
    void cursorPagingIsNewestFirstAndReturnsNoRepeats() throws Exception {
        User user = userRepository.saveAndFlush(new User("Pager", "pager@example.com"));
        createTask(user, "First", "8fdd502e-6d5d-4f5f-b657-48f70e159a51");
        createTask(user, "Second", "2b0653e0-341b-4f29-9701-f4d10d4cfd4e");
        createTask(user, "Third", "8d6e4661-dcc1-4820-8a0f-b08db3cc4e11");

        MvcResult firstPage = mockMvc.perform(get("/api/tasks")
                        .with(jwt())
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].title").value("Third"))
                .andExpect(jsonPath("$.items[1].title").value("Second"))
                .andReturn();

        String nextCursor = firstPage.getResponse().getContentAsString()
                .replaceAll(".*\\\"nextCursor\\\":\\\"([^\\\"]+)\\\".*", "$1");
        mockMvc.perform(get("/api/tasks")
                        .with(jwt())
                        .param("limit", "2")
                        .param("after", nextCursor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].title").value("First"))
                .andExpect(jsonPath("$.nextCursor").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void validRs256JwtFromLoginCanCallTaskApiAndWrongOwnerGets403() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Token User","email":"token@example.com","password":"safe-password"}
                                """))
                .andExpect(status().isCreated());
        User user = userRepository.findByEmailIgnoreCase("token@example.com").orElseThrow();

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"token@example.com","password":"safe-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andReturn();
        String token = extractToken(login);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", "a2a3b983-8d95-4c7e-8133-7b1e80a6cc6d")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody("JWT task", user.getId())))
                .andExpect(status().isCreated());

        Task task = taskRepository.findAll().getFirst();
        mockMvc.perform(patch("/api/tasks/{id}", task.getId())
                        .with(jwt().jwt(jwt -> jwt.subject("999")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void mockProviderIsPublicAndAcceptsIdempotencyHeader() throws Exception {
        mockMvc.perform(post("/mock/email")
                        .header("Idempotency-Key", "outbox-job-100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"recipient":"mock@example.com","subject":"Task","body":"Assigned"}
                                """))
                .andExpect(status().isNoContent());
    }

    private void createTask(User user, String title, String key) throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .with(jwt())
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody(title, user.getId())))
                .andExpect(status().isCreated());
    }

    private String taskBody(String title, Long userId) {
        return """
                {"title":"%s","description":"Description","priority":"%s","userId":%d}
                """.formatted(title, Priority.HIGH, userId);
    }

    private String extractToken(MvcResult result)  throws Exception {
        Matcher matcher = TOKEN.matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Login response did not contain accessToken");
        }
        return matcher.group(1);
    }

    private long taskIdFrom(MvcResult result)  throws Exception  {
        Matcher matcher = Pattern.compile("\\\"id\\\":(\\d+)")
                .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain id");
        }
        return Long.parseLong(matcher.group(1));
    }
}
