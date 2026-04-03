package com.example.courseworkitfuweb.repository;

import com.example.courseworkitfuweb.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // Find all reviews for a restaurant
    List<Review> findByReviewedRestaurant_Id(int restaurantId);

    // Find all reviews for a driver
    List<Review> findByReviewedDriver_Id(int driverId);

    // Find all reviews for a client
    List<Review> findByReviewedClient_Id(int clientId);

    // Find all reviews written by a user
    List<Review> findByReviewer_Id(int reviewerId);

    // Check if user has already reviewed a restaurant
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Review r " +
           "WHERE r.reviewer.id = :reviewerId AND r.reviewedRestaurant.id = :restaurantId")
    boolean existsByReviewerAndRestaurant(@Param("reviewerId") int reviewerId, @Param("restaurantId") int restaurantId);

    // Check if user has already reviewed a driver
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Review r " +
           "WHERE r.reviewer.id = :reviewerId AND r.reviewedDriver.id = :driverId")
    boolean existsByReviewerAndDriver(@Param("reviewerId") int reviewerId, @Param("driverId") int driverId);

    // Get average rating for restaurant
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewedRestaurant.id = :restaurantId")
    Optional<Double> getAverageRatingForRestaurant(@Param("restaurantId") int restaurantId);

    // Get average rating for driver
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewedDriver.id = :driverId")
    Optional<Double> getAverageRatingForDriver(@Param("driverId") int driverId);
}
