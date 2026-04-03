package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.Driver;
import com.example.courseworkitfuweb.model.FoodOrder;
import com.example.courseworkitfuweb.model.OrderStatus;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DriverOrderService {
    private final FoodOrderRepository foodOrderRepository;

    public DriverOrderService(FoodOrderRepository foodOrderRepository) {
        this.foodOrderRepository = foodOrderRepository;
    }

    public List<FoodOrder> getAvailableOrders() {
        return foodOrderRepository.findByDeliveryPersonIsNullAndStatusOrderByCreatedAtAsc(OrderStatus.READY_FOR_PICKUP);
    }

    public List<FoodOrder> getDriverOrders(int driverId) {
        return foodOrderRepository.findByDeliveryPersonIdOrderByCreatedAtDesc(driverId);
    }

    @Transactional
    public void claimOrder(int orderId, Driver driver) {
        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (order.getDeliveryPerson() != null) {
            throw new IllegalStateException("Order is already claimed.");
        }
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new IllegalStateException("Only READY_FOR_PICKUP orders can be claimed.");
        }
        order.setDeliveryPerson(driver);
        order.setStatus(OrderStatus.IN_DELIVERY);
        foodOrderRepository.save(order);
    }

    @Transactional
    public void completeOrder(int orderId, Driver driver) {
        FoodOrder order = foodOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (order.getDeliveryPerson() == null || order.getDeliveryPerson().getId() != driver.getId()) {
            throw new IllegalStateException("You can complete only your own orders.");
        }
        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        foodOrderRepository.save(order);
    }
}
