package com.chat.app.service;

import com.chat.app.dto.UserCreateDto;
import com.chat.app.dto.UserResponseDto;
import com.chat.app.dto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * The interface User service.
 */
public interface UserService {

    /**
     * Create user user response dto.
     *
     * @param createDto the create dto
     * @return the user response dto
     */
    UserResponseDto createUser(UserCreateDto createDto);

    /**
     * Gets user by id.
     *
     * @param id the id
     * @return the user by id
     */
    UserResponseDto getUserById(Long id);

    /**
     * Gets user by username.
     *
     * @param username the username
     * @return the user by username
     */
    List<UserResponseDto> getUserByUsernameKeyword(String username);

    /**
     * Gets all users.
     *
     * @return the all users
     */
    List<UserResponseDto> getAllUsers();

    /**
     * Gets all users.
     *
     * @param pageable the pageable
     * @return the all users
     */
    Page<UserResponseDto> getAllUsers(Pageable pageable);

    /**
     * Gets active users.
     *
     * @return the active users
     */
    List<UserResponseDto> getActiveUsers();

    /**
     * Gets inactive users.
     *
     * @return the inactive users
     */
    List<UserResponseDto> getInactiveUsers();

    /**
     * Gets users with filters.
     *
     * @param username  the username
     * @param firstName the first name
     * @param lastName  the last name
     * @param active    the active
     * @param pageable  the pageable
     * @return the users with filters
     */
    Page<UserResponseDto> getUsersWithFilters(String username, String firstName,
                                              String lastName, Boolean active, Pageable pageable);

    /**
     * Update user user response dto.
     *
     * @param id        the id
     * @param updateDto the update dto
     * @return the user response dto
     */
    UserResponseDto updateUser(Long id, UserUpdateDto updateDto);

    /**
     * Update user status user response dto.
     *
     * @param id     the id
     * @param active the active
     * @return the user response dto
     */
    UserResponseDto updateUserStatus(Long id, boolean active);

    /**
     * Delete user.
     *
     * @param id the id
     */
    void deleteUser(Long id);

    /**
     * Exists by username boolean.
     *
     * @param username the username
     * @return the boolean
     */
    boolean existsByUsername(String username);

    /**
     * Search users by name list.
     *
     * @param name the name
     * @return the list
     */
    List<UserResponseDto> searchUsersByName(String name);

    /**
     * Gets login user.
     *
     * @return the login user
     */
    UserResponseDto getLoginUser();
}
