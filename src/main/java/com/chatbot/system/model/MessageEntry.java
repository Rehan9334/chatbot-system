package com.chatbot.system.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor @AllArgsConstructor @Getter @Setter @Builder
public class MessageEntry {

	private String sender; // "USER" or "BOT"
    private String message;
    private LocalDateTime timestamp;

}
