package com.chatbot.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor @Getter @Setter @Builder
public class ChatResponse {

	private String sessionId;
	private String reply;
}
