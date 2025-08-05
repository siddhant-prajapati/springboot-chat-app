package com.chat.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponseDto {
    private String uuid;
    private String message;
    private String receiver;
    private String sender;
    private LocalDateTime sendTime;
}
