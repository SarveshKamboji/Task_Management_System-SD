package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.model.EmailJob;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Component
public class EmailProviderClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String providerUrl;

    public EmailProviderClient(
            ObjectMapper objectMapper,
            @Value("${mock.email-url}") String providerUrl) {
        this.objectMapper = objectMapper;
        this.providerUrl = providerUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public void send(EmailJob job) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(Map.of(
                    "recipient", job.getRecipient(),
                    "subject", "You have been assigned a task",
                    "body", "Task #" + job.getTask().getId() + ": " + job.getTask().getTitle()));
        } catch (JacksonException exception) {
            throw new EmailDeliveryException("Could not serialize email", exception);
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(providerUrl))
                .timeout(Duration.ofSeconds(6))
                .header("Content-Type", "application/json")
                .header("Idempotency-Key", String.valueOf(job.getId()))
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
        try {
            HttpResponse<Void> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new EmailDeliveryException("Email provider returned HTTP " + response.statusCode());
            }
        } catch (IOException exception) {
            throw new EmailDeliveryException("Email provider is unavailable", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EmailDeliveryException("Email delivery was interrupted", exception);
        }
    }

    public static class EmailDeliveryException extends RuntimeException {
        public EmailDeliveryException(String message) { super(message); }
        public EmailDeliveryException(String message, Throwable cause) { super(message, cause); }
    }
}
