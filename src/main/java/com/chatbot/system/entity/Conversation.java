package com.chatbot.system.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Short title shown in sidebar (first user message, etc.)
    private String title;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference // avoid infinite recursion User -> Conversation -> User ...
    private User user;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // this side is "parent" for JSON
    private List<Message> messages = new ArrayList<>();

    public Conversation() {
    }

    public Conversation(String title, User user) {
        this.title = title;
        this.user = user;
    }

    // getters & setters

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
}
