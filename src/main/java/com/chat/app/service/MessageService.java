package com.chat.app.service;

import com.chat.app.dto.MessageRequestDto;
import com.chat.app.dto.MessageResponseDto;
import com.chat.app.model.Message;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MessageService {

    MessageResponseDto saveMessage(MessageRequestDto message);

    List<MessageResponseDto> getMessagesBySender(Long senderId);

    List<MessageResponseDto> getMessagesByReceiver(Long receiverId);

    Optional<Message> getMessageById(String uuid);

    List<MessageResponseDto> filterMessages(Long receiverId, Long senderId);

    List<MessageResponseDto> getMessageBetweenTwoUser(Long firstUserId, Long secondUserId, Pageable pageable);

    void deleteMessageByUuid(String uuid);
}
