package com.chat.app.service.impl;

import com.chat.app.exception.DuplicateResourceException;
import com.chat.app.exception.ResourceNotFoundException;
import com.chat.app.model.User;
import com.chat.app.model.UserFriendMapping;
import com.chat.app.repository.UserFriendMappingRepository;
import com.chat.app.repository.UserRepository;
import com.chat.app.service.UserFriendMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserFriendMappingServiceImpl implements UserFriendMappingService {

    @Autowired
    private UserFriendMappingRepository userFriendMappingRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<User> getAllFriendsByUserId(Long userId) {
        return userFriendMappingRepository.findAllByUserId(userId).stream()
                .map(UserFriendMapping::getFriend).toList();
    }

    public Optional<UserFriendMapping> getUserFriendMappingByUserAndFriendId(Long userId, Long friendId) {
        return userFriendMappingRepository.findByUserIdAndFriendId(userId, friendId);
    }

    @Override
    public UserFriendMapping createUserFriendMapping(UserFriendMapping userFriendMapping) {
        User user = userRepository.findById(userFriendMapping.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found of given id"));
        userFriendMapping.setUser(user);
        User friend = userRepository.findById(userFriendMapping.getFriend().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Friend not found of given id"));
        userFriendMapping.setFriend(friend);
        Optional<UserFriendMapping> userFriendMappingOptional
                = getUserFriendMappingByUserAndFriendId(userFriendMapping.getUser().getId(), userFriendMapping.getFriend().getId());
        if (userFriendMappingOptional.isPresent()) {
            throw new DuplicateResourceException("User is already friend of given user");
        } else {
            return userFriendMappingRepository.save(userFriendMapping);
        }
    }

    @Override
    public void deleteUserFriendMapping(Long userId, Long friendId) {
        Optional<UserFriendMapping> userFriendMappingOptional
                = getUserFriendMappingByUserAndFriendId(userId, friendId);
        if (userFriendMappingOptional.isPresent()) {
            userFriendMappingRepository.deleteById(userFriendMappingOptional.get().getId());
        } else {
            throw new ResourceNotFoundException("No any user friend mapping found for given userId and friendId");
        }
    }
}
