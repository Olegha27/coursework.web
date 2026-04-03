package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.FoodOrder;
import com.example.courseworkitfuweb.model.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Integer> {
    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByBuyerIdOrderByCreatedAtDesc(int buyerId);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByDeliveryPersonIdOrderByCreatedAtDesc(int driverId);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByDeliveryPersonIsNullAndStatusOrderByCreatedAtAsc(OrderStatus status);

    @Override
    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    Optional<FoodOrder> findById(Integer integer);

    long countByRestaurantIdAndStatus(int restaurantId, OrderStatus status);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByRestaurantIdAndStatusAndCreatedAtBetween(int restaurantId, OrderStatus status, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByRestaurantIdAndStatusOrderByCreatedAtDesc(int restaurantId, OrderStatus status);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByRestaurantIdAndCreatedAtBetween(int restaurantId, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = {"buyer", "restaurant", "deliveryPerson", "items"})
    List<FoodOrder> findByRestaurantIdOrderByCreatedAtDesc(int restaurantId);
}