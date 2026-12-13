
package com.example.TaskManagementSys.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testConstructor() {
        User user = new User("Sarvesh", "sarvesh@mail.com");

        assertEquals("Sarvesh", user.getName());
        assertEquals("sarvesh@mail.com", user.getEmail());
        assertNull(user.getId());
    }

    @Test
    void testOnCreate() {
        User user = new User("Sarvesh", "sarvesh@mail.com");

        assertNull(user.getCreatedAt());

        user.onCreate();

        assertNotNull(user.getCreatedAt());
    }

    @Test
    void testSetters() {
        User user = new User("Sarvesh", "sarvesh@mail.com");

        user.setName("Ravi");
        user.setEmail("ravi@mail.com");

        assertEquals("Ravi", user.getName());
        assertEquals("ravi@mail.com", user.getEmail());
    }
}
