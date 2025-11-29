package com.chatbot.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chatbot.system.entity.Conversation;
import com.chatbot.system.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {


    List<Message> findByConversation(Conversation conversation);

    List<Message> findByConversationOrderByTimestampAsc(Conversation conversation);
}
