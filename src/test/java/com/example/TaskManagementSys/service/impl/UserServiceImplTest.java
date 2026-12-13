
package com.example.TaskManagementSys.service.impl;

import com.example.TaskManagementSys.dto.request.UserRequestDTO;
import com.example.TaskManagementSys.dto.request.UserPatchRequestDTO;
import com.example.TaskManagementSys.dto.response.UserResponseDTO;
import com.example.TaskManagementSys.exception.*;
import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.UserRepository;
import com.example.TaskManagementSys.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    TaskRepository taskRepository;

    @InjectMocks
    UserServiceImpl userService;

    User user;

    @BeforeEach
    void setUp() {
        user = new User("Sarvesh", "sarvesh@mail.com");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    // Create user
    @Test
    void createUser() {
        when(userRepository.existsByEmailIgnoreCase("ravi@mail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            ReflectionTestUtils.setField(u, "id", 2L);
            return u;
        });

        UserResponseDTO result =
                userService.createUser(new UserRequestDTO("Ravi", "ravi@mail.com"));

        assertEquals(2L, result.getId());
        assertEquals("Ravi", result.getName());
        verify(userRepository).save(any(User.class));
    }

    // Duplicate email
    @Test
    void createUserWithExistingEmail() {
        when(userRepository.existsByEmailIgnoreCase("sarvesh@mail.com"))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                userService.createUser(
                        new UserRequestDTO("Other", "sarvesh@mail.com")));
    }

    // Get user by ID
    @Test
    void getUserById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDTO result = userService.getUserById(1L);

        assertEquals("Sarvesh", result.getName());
        assertEquals("sarvesh@mail.com", result.getEmail());
    }

    // User not found
    @Test
    void getUserByIdNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(99L));
    }

    // Get all users
    @Test
    void getAllUsers() {
        User second = new User("Ravi", "ravi@mail.com");
        when(userRepository.findAll()).thenReturn(List.of(user, second));

        List<UserResponseDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("Sarvesh", result.get(0).getName());
    }

    // Update user
    @Test
    void updateUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("new@mail.com", 1L))
                .thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponseDTO result = userService.updateUser(
                1L, new UserRequestDTO("New Name", "new@mail.com"));

        assertEquals("New Name", result.getName());
        assertEquals("new@mail.com", result.getEmail());
    }

    // Update with duplicate email
    @Test
    void updateUserWithDuplicateEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("ravi@mail.com", 1L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                userService.updateUser(
                        1L, new UserRequestDTO("Sarvesh", "ravi@mail.com")));
    }

    // Patch only name


    @Test
    void patchUserWhenOnlyNameSent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPatchRequestDTO patch = new UserPatchRequestDTO();
        patch.setName("  Sarvesh K  ");

        UserResponseDTO result = userService.patchUser(1L, patch);

        assertEquals("Sarvesh K", result.getName());
        assertEquals("sarvesh@mail.com", result.getEmail());

        verify(userRepository, never())
                .existsByEmailIgnoreCaseAndIdNot(any(), any());
    }

    @Test
    void patchUserWhenNameAndEmailSent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("new@mail.com", 1L))
                .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPatchRequestDTO patch = new UserPatchRequestDTO();
        patch.setName("New Name");
        patch.setEmail("new@mail.com");

        UserResponseDTO result = userService.patchUser(1L, patch);

        assertEquals("New Name", result.getName());
        assertEquals("new@mail.com", result.getEmail());
    }

    @Test
    void patchUserWhenNoFieldsSent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO result = userService.patchUser(1L, new UserPatchRequestDTO());

        assertEquals("Sarvesh", result.getName());
        assertEquals("sarvesh@mail.com", result.getEmail());

        verify(userRepository, never())
                .existsByEmailIgnoreCaseAndIdNot(any(), any());
    }



    // Patch with duplicate email
    @Test
    void patchUserWithDuplicateEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("ravi@mail.com", 1L))
                .thenReturn(true);

        UserPatchRequestDTO patch = new UserPatchRequestDTO();
        patch.setEmail("ravi@mail.com");

        assertThrows(DuplicateResourceException.class,
                () -> userService.patchUser(1L, patch));
    }

    // Delete user without tasks
    @Test
    void deleteUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.existsByUserId(1L)).thenReturn(false);

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    // Cannot delete user who has tasks
    @Test
    void deleteUserWithTasks() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> userService.deleteUser(1L));

        verify(userRepository, never()).delete(user);
    }

    // Delete user who does not exist
    @Test
    void deleteUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.deleteUser(99L));

        verifyNoInteractions(taskRepository);
    }
}
