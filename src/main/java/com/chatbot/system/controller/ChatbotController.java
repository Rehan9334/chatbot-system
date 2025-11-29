package com.chatbot.system.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.chatbot.system.dto.ChatRequest;
import com.chatbot.system.entity.Conversation;
import com.chatbot.system.entity.Message;
import com.chatbot.system.entity.User;
import com.chatbot.system.service.ChatbotService;
import com.chatbot.system.service.UserService;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin("*")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private UserService userService;

    // SEND MESSAGE
    @PostMapping
    public Map<String, Object> chat(@RequestBody ChatRequest req, Principal principal) {
        User user = userService.findByUsername(principal.getName());

        String reply = chatbotService.sendMessage(
                req.getConversationId(),
                req.getMessage(),
                user
        );

        Map<String, Object> res = new HashMap<>();
        res.put("reply", reply);
        return res;
    }

    // HISTORY FOR ONE CONVERSATION
    @GetMapping("/history/{conversationId}")
    public List<Message> history(@PathVariable Long conversationId, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        return chatbotService.getHistory(conversationId, user);
    }

    // LIST CONVERSATIONS FOR LOGGED-IN USER (A)
    @GetMapping("/conversations")
    public List<Conversation> getUserConversations(Principal principal) {
        User user = userService.findByUsername(principal.getName());
        return chatbotService.getUserConversations(user);
    }

    // DELETE CONVERSATION (B)
    @DeleteMapping("/{conversationId}")
    public void deleteConversation(@PathVariable Long conversationId, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        chatbotService.deleteConversation(conversationId, user);
    }

    // EXPORT CONVERSATION AS PDF (F)
    @GetMapping("/export/{conversationId}")
    public void exportConversation(@PathVariable Long conversationId,
                                   Principal principal,
                                   HttpServletResponse response) throws Exception {
        User user = userService.findByUsername(principal.getName());
        byte[] pdf = chatbotService.exportConversationPdf(conversationId, user);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"chat-" + conversationId + ".pdf\"");
        response.getOutputStream().write(pdf);
        response.getOutputStream().flush();
    }
}
