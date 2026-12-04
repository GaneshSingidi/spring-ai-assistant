package com.example.springaihello.repository;

import com.example.springaihello.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findAllByOrderByCreatedAtDesc();

    List<ChatHistory> findByTopicIgnoreCaseOrderByCreatedAtDesc(String topic);
}
