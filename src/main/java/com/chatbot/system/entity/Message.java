package com.chatbot.system.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sender;   // "USER" or "BOT"
    private String text;

    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "conversation_id")
    @JsonBackReference // prevent recursion Conversation -> messages -> conversation ...
    private Conversation conversation;

    public Message() {
    }

    public Message(String sender, String text, LocalDateTime timestamp, Conversation conversation) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.conversation = conversation;
    }

    // getters & setters

    public Long getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }
}
