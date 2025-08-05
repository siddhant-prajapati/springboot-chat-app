package com.chat.app.service.impl;

import com.chat.app.dto.UserCreateDto;
import com.chat.app.dto.UserResponseDto;
import com.chat.app.dto.UserUpdateDto;
import com.chat.app.exception.DuplicateResourceException;
import com.chat.app.exception.ResourceNotFoundException;
import com.chat.app.model.User;
import com.chat.app.repository.UserRepository;
import com.chat.app.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDto createUser(UserCreateDto createDto) {
        log.info("Creating new user with username: {}", createDto.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(createDto.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + createDto.getUsername());
        }

        User user = User.builder()
                .username(createDto.getUsername())
                .password(passwordEncoder.encode(createDto.getPassword()))
                .firstName(createDto.getFirstName())
                .lastName(createDto.getLastName())
                .active(createDto.isActive())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return mapToResponseDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        log.debug("Fetching user by ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return mapToResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getUserByUsernameKeyword(String username) {
        log.debug("Fetching user by username: {}", username);
        List<User> users = userRepository.fetchByUsernameKeyword(username);
        return users.stream().map(this::mapToResponseDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        log.debug("Fetching users with pagination: {}", pageable);
        return userRepository.findAll(pageable)
                .map(this::mapToResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getActiveUsers() {
        log.debug("Fetching active users");
        return userRepository.findByActiveTrue().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getInactiveUsers() {
        log.debug("Fetching inactive users");
        return userRepository.findByActiveFalse().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDto> getUsersWithFilters(String username, String firstName,
                                                     String lastName, Boolean active, Pageable pageable) {
        log.debug("Fetching users with filters - username: {}, firstName: {}, lastName: {}, active: {}",
                username, firstName, lastName, active);
        return userRepository.findUsersWithFilters(username, firstName, lastName, active, pageable)
                .map(this::mapToResponseDto);
    }

    @Override
    public UserResponseDto updateUser(Long id, UserUpdateDto updateDto) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        // Check username uniqueness if being updated
        if (StringUtils.hasText(updateDto.getUsername()) &&
                !updateDto.getUsername().equals(user.getUsername()) &&
                userRepository.existsByUsername(updateDto.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + updateDto.getUsername());
        }

        // Update fields if provided
        if (StringUtils.hasText(updateDto.getUsername())) {
            user.setUsername(updateDto.getUsername());
        }
        if (StringUtils.hasText(updateDto.getPassword())) {
            user.setPassword(passwordEncoder.encode(updateDto.getPassword()));
        }
        if (StringUtils.hasText(updateDto.getFirstName())) {
            user.setFirstName(updateDto.getFirstName());
        }
        if (StringUtils.hasText(updateDto.getLastName())) {
            user.setLastName(updateDto.getLastName());
        }
        if (updateDto.getActive() != null) {
            user.setActive(updateDto.getActive());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());

        return mapToResponseDto(updatedUser);
    }

    @Override
    public UserResponseDto getLoginUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found of username : "+username));
        return mapToResponseDto(user);
    }

    @Override
    public UserResponseDto updateUserStatus(Long id, boolean active) {
        log.info("Updating user status - ID: {}, active: {}", id, active);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        user.setActive(active);
        User updatedUser = userRepository.save(user);

        return mapToResponseDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> searchUsersByName(String name) {
        log.debug("Searching users by name: {}", name);
        return userRepository.findByFirstNameOrLastNameContaining(name).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .active(user.isActive())
                .build();
    }
}
