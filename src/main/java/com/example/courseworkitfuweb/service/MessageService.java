package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.FoodOrder;
import com.example.courseworkitfuweb.model.Message;
import com.example.courseworkitfuweb.model.OrderStatus;
import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import com.example.courseworkitfuweb.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final FoodOrderRepository foodOrderRepository;

    public MessageService(MessageRepository messageRepository, FoodOrderRepository foodOrderRepository) {
        this.messageRepository = messageRepository;
        this.foodOrderRepository = foodOrderRepository;
    }

    public List<Message> getMessages(int orderId) {
        return messageRepository.findByOrderIdOrderBySentAtAsc(orderId);
    }

    public FoodOrder getOrder(int orderId) {
        return foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
    }

    public boolean isReadOnly(FoodOrder order) {
        return order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED;
    }

    public boolean canAccess(FoodOrder order, User user) {
        if (user.isAdmin()) return false;
        if (order.getBuyer() != null && order.getBuyer().getId() == user.getId()) return true;
        if (order.getDeliveryPerson() != null && order.getDeliveryPerson().getId() == user.getId()) return true;
        return false;
    }

    @Transactional
    public void sendMessage(int orderId, User sender, String text) {
        FoodOrder order = getOrder(orderId);
        if (!canAccess(order, sender)) {
            throw new IllegalStateException("You do not have access to this chat.");
        }
        if (isReadOnly(order)) {
            throw new IllegalStateException("Chat is read-only for completed orders.");
        }

        Message message = new Message();
        message.setOrder(order);
        message.setSender(sender);
        message.setText(text);
        message.setSentAt(LocalDateTime.now());
        message.setEdited(false);
        messageRepository.save(message);
    }
}
