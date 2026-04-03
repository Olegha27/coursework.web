package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.OrderStatus;
import com.example.courseworkitfuweb.repository.DishRepository;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import com.example.courseworkitfuweb.dto.RestaurantStats;
import org.springframework.stereotype.Service;

public class RestaurantStatsService {
    private final DishRepository dishRepository;
    private final FoodOrderRepository foodOrderRepository;

    public RestaurantStatsService(DishRepository dishRepository, FoodOrderRepository foodOrderRepository) {
        this.dishRepository = dishRepository;
        this.foodOrderRepository = foodOrderRepository;
    }

    public RestaurantStats getRestaurantStats(int restaurantId) {
        long dishCount = dishRepository.countByRestaurantId(restaurantId);
        long pendingOrders = foodOrderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.PENDING);
        long preparingOrders = foodOrderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.PREPARING);
        long readyOrders = foodOrderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.READY_FOR_PICKUP);
        return new RestaurantStats(dishCount, pendingOrders, preparingOrders, readyOrders);
    }
}
