package com.chat.app.repository;

import com.chat.app.dto.MessageResponseDto;
import com.chat.app.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {
    List<Message> findBySenderId(Long senderId);
    List<Message> findByReceiverId(Long receiverId);

    @Query("SELECT new com.chat.app.dto.MessageResponseDto(" +
            "m.uuid ,m.message, m.sender.username, m.receiver.username, m.sendTime" +
            ") FROM Message m WHERE (:receiverId IS NULL OR m.receiver.id = :receiverId) " +
            "AND (:senderId IS NULL OR m.sender.id = :senderId)")
    List<MessageResponseDto> findByReceiverIdAndSenderId(Long receiverId, Long senderId);

    @Query("SELECT new com.chat.app.dto.MessageResponseDto(" +
            "m.uuid ,m.message, m.receiver.username, m.sender.username, m.sendTime" +
            ") FROM Message m WHERE " +
            "(m.sender.id=:firstUserId AND m.receiver.id=:secondUserId) OR " +
            "(m.sender.id=:secondUserId AND m.receiver.id=:firstUserId)")
    Page<MessageResponseDto> findByUserIds(Long firstUserId, Long secondUserId, Pageable pageable);

    void deleteByUuid(String uuid);
}
