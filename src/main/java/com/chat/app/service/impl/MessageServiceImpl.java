package com.chat.app.service.impl;

import com.chat.app.dto.MessageRequestDto;
import com.chat.app.dto.MessageResponseDto;
import com.chat.app.exception.ResourceNotFoundException;
import com.chat.app.model.Message;
import com.chat.app.model.User;
import com.chat.app.repository.MessageRepository;
import com.chat.app.repository.UserRepository;
import com.chat.app.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public MessageResponseDto saveMessage(MessageRequestDto messageRequestDto) {
        if (!StringUtils.hasText(messageRequestDto.getSender())) {
            messageRequestDto.setSender(SecurityContextHolder.getContext().getAuthentication().getName());
        }
        Message message = new Message();
        message.setMessage(messageRequestDto.getMessage());
        Optional<User> optionalSender = userRepository.findByUsername(messageRequestDto.getSender());
        if (optionalSender.isEmpty()) {
            throw new ResourceNotFoundException("Receiver not found");
        }
        message.setSender(optionalSender.get());
        message.setIsRead(false);
        message.setSendTime(LocalDateTime.now());
        validateMessage(messageRequestDto, message);
        return messageToResponse(messageRepository.save(message));
    }

    public MessageResponseDto messageToResponse(Message message) {
        return new MessageResponseDto(
                message.getUuid(),
                message.getMessage(),
                message.getReceiver().getUsername(),
                message.getSender().getUsername(),
                message.getSendTime());
    }

    private void validateMessage(MessageRequestDto messageRequestDto, Message message) {
        Optional<User> optionalReceiver = userRepository.findByUsername(messageRequestDto.getReceiver());
        if (optionalReceiver.isEmpty()) {
            throw new ResourceNotFoundException("Receiver not found");
        }
        message.setReceiver(optionalReceiver.get());
    }

    @Override
    public List<MessageResponseDto> getMessagesBySender(Long senderId) {
        return messageRepository.findBySenderId(senderId).stream().map(this::messageToResponse).toList();
    }

    @Override
    public List<MessageResponseDto> getMessagesByReceiver(Long receiverId) {
        return messageRepository.findByReceiverId(receiverId).stream().map(this::messageToResponse).toList();
    }

    @Override
    public Optional<Message> getMessageById(String uuid) {
        return messageRepository.findById(uuid);
    }

    @Override
    public List<MessageResponseDto> filterMessages(Long receiverId, Long senderId) {
        return messageRepository.findByReceiverIdAndSenderId(receiverId, senderId);
    }

    @Override
    public List<MessageResponseDto> getMessageBetweenTwoUser(Long firstUserId, Long secondUserId, Pageable pageable) {
        return messageRepository.findByUserIds(firstUserId, secondUserId, pageable).getContent();
    }

    @Override
    public void deleteMessageByUuid(String uuid) {
        messageRepository.deleteByUuid(uuid);
    }
}
