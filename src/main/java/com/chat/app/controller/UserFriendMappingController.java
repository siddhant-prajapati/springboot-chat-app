package com.chat.app.controller;

import com.chat.app.model.User;
import com.chat.app.model.UserFriendMapping;
import com.chat.app.service.UserFriendMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class UserFriendMappingController {

    @Autowired
    private UserFriendMappingService userFriendMappingService;

    // Get all friends of a user
    @GetMapping("/{userId}")
    public ResponseEntity<List<User>> getAllFriends(@PathVariable Long userId) {
        List<User> friends = userFriendMappingService.getAllFriendsByUserId(userId);
        return ResponseEntity.ok(friends);
    }

    // Create a new user-friend mapping (add friend)
    @PostMapping
    public ResponseEntity<UserFriendMapping> addFriend(@RequestBody UserFriendMapping mapping) {
        UserFriendMapping created = userFriendMappingService.createUserFriendMapping(mapping);
        return ResponseEntity.ok(created);
    }

    // Delete a friend mapping
    @DeleteMapping("/{userId}/{friendId}")
    public ResponseEntity<String> deleteFriend(@PathVariable Long userId, @PathVariable Long friendId) {
        userFriendMappingService.deleteUserFriendMapping(userId, friendId);
        return ResponseEntity.ok("Friend removed successfully");
    }
}
