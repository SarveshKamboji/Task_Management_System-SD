package com.example.TaskManagementSys.service;

import com.example.TaskManagementSys.dto.request.EmailMessageRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class MockEmailProvider {

    private static final Logger log = LoggerFactory.getLogger(MockEmailProvider.class);
    private final Set<String> deliveredKeys = ConcurrentHashMap.newKeySet();
    private final double failureRate;
    private final long delayMs;

    public MockEmailProvider(
            @Value("${mock.failure-rate:0.3}") double failureRate,
            @Value("${mock.delay-ms:3000}") long delayMs) {
        this.failureRate = failureRate;
        this.delayMs = delayMs;
    }

    public void send(String idempotencyKey, EmailMessageRequestDTO message) {
        delay();
        if (ThreadLocalRandom.current().nextDouble() < failureRate) {
            throw new EmailProviderFailureException("Mock email provider failed intentionally");
        }
        if (!deliveredKeys.add(idempotencyKey)) {
            log.info("Mock email ignored duplicate Idempotency-Key={}", idempotencyKey);
            return;
        }
        log.info("Mock email sent to {} with Idempotency-Key={}",
                message.getRecipient(), idempotencyKey);
    }

    private void delay() {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EmailProviderFailureException("Mock email provider was interrupted");
        }
    }

    public static class EmailProviderFailureException extends RuntimeException {
        public EmailProviderFailureException(String message) { super(message); }
    }
}
