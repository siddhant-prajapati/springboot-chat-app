package com.chat.app.controller;

import com.chat.app.dto.UserCreateDto;
import com.chat.app.dto.UserResponseDto;
import com.chat.app.dto.UserUpdateDto;
import com.chat.app.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserCreateDto createDto) {
        log.info("Creating user with username: {}", createDto.getUsername());
        UserResponseDto user = userService.createUser(createDto);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable @Min(1) Long id) {
        log.debug("Getting user by ID: {}", id);
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<List<UserResponseDto>> getUserByUsername(@PathVariable String username) {
        log.debug("Getting user by username: {}", username);
        List<UserResponseDto> users = userService.getUserByUsernameKeyword(username);
        return ResponseEntity.ok(users);
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDto>> searchUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<UserResponseDto> users = userService.getUsersWithFilters(
                username, firstName, lastName, active, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/login")
    public ResponseEntity<UserResponseDto> loginUser() {
        return ResponseEntity.ok(userService.getLoginUser());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody UserUpdateDto updateDto) {
        log.info("Updating user with ID: {}", id);
        UserResponseDto updatedUser = userService.updateUser(id, updateDto);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponseDto> updateUserStatus(
            @PathVariable @Min(1) Long id,
            @RequestParam boolean active) {
        log.info("Updating user status - ID: {}, active: {}", id, active);
        UserResponseDto updatedUser = userService.updateUserStatus(id, active);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Min(1) Long id) {
        log.info("Deleting user with ID: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkUsernameExists(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }
}
