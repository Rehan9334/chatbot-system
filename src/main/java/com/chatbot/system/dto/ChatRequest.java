package com.chatbot.system.dto;

import lombok.Data;

@Data
public class ChatRequest {

	private Long conversationId;
    private String message;
	public ChatRequest(Long conversationId, String message) {
		super();
		this.conversationId = conversationId;
		this.message = message;
	}
    
    
}