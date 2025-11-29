package com.chatbot.system.service;

import org.springframework.stereotype.Service;

@Service
public class AiClient {

    // TODO: replace with real GPT/OpenAI/Gemini integration
    public String ask(String prompt) {
        // For now just echo
        return " (AI demo reply) You said: " + prompt;
    }

}
