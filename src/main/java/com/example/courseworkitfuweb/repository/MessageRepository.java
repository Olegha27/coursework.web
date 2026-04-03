package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.Message;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {

    @EntityGraph(attributePaths = {"sender", "order"})
    List<Message> findByOrderIdOrderBySentAtAsc(int orderId);
}