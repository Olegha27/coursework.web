package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
}