package com.example.courseworkitfuweb.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Message")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(length = 1000, nullable = false)
    private String text;

    @ManyToOne
    private FoodOrder order;

    @ManyToOne
    private User sender;

    private LocalDateTime sentAt;
    private boolean edited;

    public Message() {
    }

    public Message(String text, FoodOrder order, User sender) {
        this.text = text;
        this.order = order;
        this.sender = sender;
        this.sentAt = LocalDateTime.now();
        this.edited = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public FoodOrder getOrder() { return order; }
    public void setOrder(FoodOrder order) { this.order = order; }
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public boolean isEdited() { return edited; }
    public void setEdited(boolean edited) { this.edited = edited; }

    @Override
    public String toString() {
        String senderName = sender != null ? sender.getUsername() : "Unknown";
        String time = sentAt != null ? sentAt.toString() : "";
        String editMark = edited ? " (edited)" : "";
        return "[" + time + "] " + senderName + ": " + text + editMark;
    }
}