package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Integer> {
    List<Dish> findByRestaurantIdAndIsAvailableTrueOrderByTitleAsc(int restaurantId);

    long countByRestaurantId(int restaurantId);

    List<Dish> findByRestaurantIdOrderByCategoryAscTitleAsc(int restaurantId);
}
