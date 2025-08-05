package com.chat.app.controller;


import com.chat.app.dto.ChatMessage;
import com.chat.app.dto.MessageRequestDto;
import com.chat.app.model.User;
import com.chat.app.repository.UserRepository;
import com.chat.app.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.time.Instant;

@Controller
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageService messageService;

    @MessageMapping("/chat.private")
    public void sendPrivateMessage(ChatMessage message, Principal principal) {
        try {
            // Get sender username from principal (set during WebSocket connection)
            String senderUsername = principal.getName();
            if (!StringUtils.hasText(message.getContent())) {
                return;
            }

            // Validate sender exists
            User sender = userRepository.findByUsername(senderUsername)
                    .orElseThrow(() -> new RuntimeException("Sender not found: " + senderUsername));

            // Validate receiver exists
            User receiver = userRepository.findByUsername(message.getReceiverUsername())
                    .orElseThrow(() -> new RuntimeException("Receiver not found: " + message.getReceiverUsername()));

            // Set message properties
            message.setSenderUsername(senderUsername);
            message.setTimestamp(Instant.now());

            // Send to receiver
            messagingTemplate.convertAndSendToUser(
                    receiver.getUsername(),
                    "/queue/messages",
                    message
            );

            // Optional: Send back to sender as confirmation
            messagingTemplate.convertAndSendToUser(
                    sender.getUsername(),
                    "/queue/messages",
                    message
            );

            MessageRequestDto messageRequestDto = new MessageRequestDto(message.getContent(), message.getReceiverUsername(), senderUsername);
            messageService.saveMessage(messageRequestDto);
            log.info("Message saved successfully");
        } catch (Exception e) {
            System.err.println("Error sending private message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}