package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {
    List<Restaurant> findByIsOpenTrueOrderByUsernameAsc();
    List<Restaurant> findByOrderByUsernameAsc();
}