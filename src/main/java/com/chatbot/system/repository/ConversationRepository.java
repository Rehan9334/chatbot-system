package com.chatbot.system.repository;

import java.util.List;



import org.springframework.data.jpa.repository.JpaRepository;

import com.chatbot.system.entity.Conversation;
import com.chatbot.system.entity.User;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

	// all conversations for a user, newest first
    List<Conversation> findByUserOrderByIdDesc(User user);
}
