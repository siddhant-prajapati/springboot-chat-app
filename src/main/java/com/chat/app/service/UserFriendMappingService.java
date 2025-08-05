package com.chat.app.service;

import com.chat.app.model.User;
import com.chat.app.model.UserFriendMapping;

import java.util.List;

public interface UserFriendMappingService {

    List<User> getAllFriendsByUserId(Long userId);

    UserFriendMapping createUserFriendMapping(UserFriendMapping userFriendMapping);

    void deleteUserFriendMapping(Long userId, Long friendId);
}
