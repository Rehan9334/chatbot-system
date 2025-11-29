package com.chatbot.system.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.chatbot.system.entity.Conversation;
import com.chatbot.system.entity.Message;
import com.chatbot.system.entity.User;
import com.chatbot.system.repository.ConversationRepository;
import com.chatbot.system.repository.MessageRepository;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;

@Service
public class ChatbotService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private AiClient aiClient; // for future GPT integration

    // ====== SIMPLE RULE-BASED FALLBACK ======
    private String generateSimpleReply(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Please type something so I can help you 🙂";
        }

        String msg = userMessage.toLowerCase();

        if (msg.contains("hi") || msg.contains("hello") || msg.contains("hey")) {
            return "Hi there! 👋 How can I help you today?";
        }

        if (msg.contains("time")) {
            LocalTime now = LocalTime.now();
            return "Current time is: " + now.getHour() + ":" + String.format("%02d", now.getMinute());
        }

        if (msg.contains("help")) {
            return "I'm a simple chatbot. Say 'hi', ask for 'time', or chat casually!";
        }

        // 👉 USE AI HOOK HERE (D)
        String aiReply = aiClient.ask(userMessage);
        return aiReply;
    }

    // ====== MAIN SEND MESSAGE ======
    public String sendMessage(Long conversationId, String message, User user) {

        Conversation conversation;

        if (conversationId == null) {
            // Title = first 30 chars of message
            String title = message == null ? "New chat" :
                    message.trim().length() > 30 ? message.trim().substring(0, 30) + "..." : message.trim();

            conversation = new Conversation(title, user);
            conversationRepository.save(conversation);
        } else {
            conversation = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
        }

        String reply = generateSimpleReply(message);
        LocalDateTime now = LocalDateTime.now();

        messageRepository.save(new Message("USER", message, now, conversation));
        messageRepository.save(new Message("BOT", reply, now, conversation));

        return reply;
    }

    public List<Message> getHistory(Long conversationId, User user) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        if (!conversation.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden");
        }

        return messageRepository.findByConversationOrderByTimestampAsc(conversation);
    }

    public List<Conversation> getUserConversations(User user) {
        return conversationRepository.findByUserOrderByIdDesc(user);
    }

    // ====== DELETE CONVERSATION (B) ======
    public void deleteConversation(Long conversationId, User user) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        if (!conversation.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden");
        }

        conversationRepository.delete(conversation);
    }

    // ====== EXPORT PDF (F) ======
    public byte[] exportConversationPdf(Long conversationId, User user) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        if (!conversation.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden");
        }

        List<Message> messages = messageRepository.findByConversationOrderByTimestampAsc(conversation);

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);

            doc.open();
            doc.add(new Paragraph("Chat: " + conversation.getTitle()));
            doc.add(new Paragraph("User: " + user.getUsername()));
            doc.add(new Paragraph(" "));
            for (Message m : messages) {
                String line = String.format("[%s] %s: %s",
                        m.getTimestamp(), m.getSender(), m.getText());
                doc.add(new Paragraph(line));
            }
            doc.close();

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export PDF", e);
        }
    }
}
