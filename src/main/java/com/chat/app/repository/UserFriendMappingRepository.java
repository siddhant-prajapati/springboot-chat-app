package com.chat.app.repository;

import com.chat.app.model.UserFriendMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFriendMappingRepository extends JpaRepository<UserFriendMapping, Long> {

    List<UserFriendMapping> findAllByUserId(Long userId);

    Optional<UserFriendMapping> findByUserIdAndFriendId(Long userId, Long friendId);


}
