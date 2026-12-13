
package com.example.TaskManagementSys.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomExceptionsTest {

    @Test
    void testResourceNotFound() {
        ResourceNotFoundException ex =
                new ResourceNotFoundException("custom message");

        assertEquals("custom message", ex.getMessage());
    }

    @Test
    void testResourceNotFoundWithId() {
        ResourceNotFoundException ex =
                new ResourceNotFoundException("Task", 5L);

        assertEquals("Task not found with id: 5", ex.getMessage());
    }

    @Test
    void testDuplicateResource() {
        DuplicateResourceException ex =
                new DuplicateResourceException("duplicate");

        assertEquals("duplicate", ex.getMessage());
    }

    @Test
    void testBusinessRule() {
        BusinessRuleException ex =
                new BusinessRuleException("rule broken");

        assertEquals("rule broken", ex.getMessage());
    }

    @Test
    void testRuntimeExceptions() {
        assertTrue(new ResourceNotFoundException("x") instanceof RuntimeException);
        assertTrue(new DuplicateResourceException("x") instanceof RuntimeException);
        assertTrue(new BusinessRuleException("x") instanceof RuntimeException);
    }
}
