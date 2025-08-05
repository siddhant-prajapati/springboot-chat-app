package com.chat.app.repository;

import com.chat.app.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByActiveTrue();

    List<User> findByActiveFalse();

    @Query("SELECT u FROM User u WHERE u.firstName LIKE %:name% OR u.lastName LIKE %:name%")
    List<User> findByFirstNameOrLastNameContaining(@Param("name") String name);

    Page<User> findByActiveTrue(Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
            "(:username IS NULL OR u.username = :username) AND " +
            "(:firstName IS NULL OR u.firstName = :firstName) AND " +
            "(:lastName IS NULL OR u.lastName = :lastName) AND " +
            "(:active IS NULL OR u.active = :active)")
    Page<User> findUsersWithFilters(@Param("username") String username,
                                    @Param("firstName") String firstName,
                                    @Param("lastName") String lastName,
                                    @Param("active") Boolean active,
                                    Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.username LIKE :username%")
    List<User> fetchByUsernameKeyword(String username);
}