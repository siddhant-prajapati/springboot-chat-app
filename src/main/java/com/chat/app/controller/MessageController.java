package com.chat.app.controller;

import com.chat.app.dto.MessageRequestDto;
import com.chat.app.dto.MessageResponseDto;
import com.chat.app.model.Message;
import com.chat.app.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponseDto> createMessage(@RequestBody MessageRequestDto message) {
        return new ResponseEntity<>(messageService.saveMessage(message), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MessageResponseDto>> filterMessages(
            @RequestParam(name = "receiverId", required = false) Long receiverId,
            @RequestParam(name = "senderId", required = false) Long senderId
    ) {
        return ResponseEntity.ok(messageService.filterMessages(receiverId, senderId));
    }

    @GetMapping("/users/{firstUserId}/{secondUserId}")
    public ResponseEntity<List<MessageResponseDto>> getMessagesBetweenTwoUsers(
            @PathVariable(name = "firstUserId") Long firstUserId,
            @PathVariable(name = "secondUserId") Long secondUserId,
            @RequestParam(name = "pageNo", defaultValue = "0") int pageNo,
            @RequestParam(name = "pageSize", defaultValue = "100") int pageSize,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection,
            @RequestParam(name = "sortBy", defaultValue = "sendTime") String sortBy
    ) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.Direction.fromString(sortDirection), sortBy);
        return ResponseEntity.ok(messageService.getMessageBetweenTwoUser(firstUserId, secondUserId, pageable));
    }


    @GetMapping("/{uuid}")
    public ResponseEntity<Message> getMessageById(@PathVariable String uuid) {
        return messageService.getMessageById(uuid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{uuid}")
    public void deleteMessageByUuid(@PathVariable String uuid) {
        messageService.deleteMessageByUuid(uuid);
    }
}
