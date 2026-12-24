package com.example.TaskManagementSys.service.impl;
import com.example.TaskManagementSys.dto.request.UserPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.UserRequestDTO;
import com.example.TaskManagementSys.dto.response.UserResponseDTO;
import com.example.TaskManagementSys.exception.BusinessRuleException;
import com.example.TaskManagementSys.exception.DuplicateResourceException;
import com.example.TaskManagementSys.exception.ResourceNotFoundException;
import com.example.TaskManagementSys.model.User;
import com.example.TaskManagementSys.repository.TaskRepository;
import com.example.TaskManagementSys.repository.UserRepository;
import com.example.TaskManagementSys.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.example.TaskManagementSys.dto.request.UserRegistrationRequestDTO;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException(
                    "User already exists with email: " + request.getEmail());
        }

        User user = new User(request.getName().trim(), request.getEmail().trim());
        User saved = userRepository.save(user);
        return toResponse(saved);
    }
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        return toResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }


    @Override
    public UserResponseDTO registerUser(UserRegistrationRequestDTO request) {

        String email = request.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(
                    "User already exists with email: " + email);
        }

        User user = new User(
                request.getName().trim(),
                email
        );

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);

        return toResponse(saved);
    }


    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO request) {
        User user = findUserOrThrow(id);

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException(
                    "Email is already used by another user: " + request.getEmail());
        }

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim());
        return toResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);

        if (taskRepository.existsByUserId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete user " + id + " because they still have tasks");
        }

        userRepository.delete(user);
    }

    // ---------- helpers ----------

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }

    @Override
    public UserResponseDTO patchUser(Long id, UserPatchRequestDTO request) {
        User user = findUserOrThrow(id);

        if (request.getName() != null) {
            user.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException(
                        "Email is already used by another user: " + email);
            }
            user.setEmail(email);
        }

        return toResponse(userRepository.save(user));
    }

}
