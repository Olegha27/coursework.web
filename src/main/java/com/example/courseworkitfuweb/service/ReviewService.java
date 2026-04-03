package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.*;
import com.example.courseworkitfuweb.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Create a review for a restaurant
     */
    public Review createRestaurantReview(User reviewer, Restaurant restaurant, String title, String text, int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        // Check if user already reviewed this restaurant
        if (reviewRepository.existsByReviewerAndRestaurant(reviewer.getId(), restaurant.getId())) {
            throw new IllegalStateException("You have already reviewed this restaurant");
        }

        Review review = new Review();
        review.setReviewer(reviewer);
        review.setReviewedRestaurant(restaurant);
        review.setTitle(title);
        review.setText(text);
        review.setRating(rating);
        review.setReviewDate(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    /**
     * Create a review for a driver (restaurant or client)
     */
    public Review createDriverReview(User reviewer, Driver driver, String text, int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        // Check if user already reviewed this driver
        if (reviewRepository.existsByReviewerAndDriver(reviewer.getId(), driver.getId())) {
            throw new IllegalStateException("You have already reviewed this driver");
        }

        Review review = new Review();
        review.setReviewer(reviewer);
        review.setReviewedDriver(driver);
        review.setText(text);
        review.setRating(rating);
        review.setReviewDate(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    /**
     * Create a review for a client (driver or restaurant)
     */
    public Review createClientReview(User reviewer, Client client, String text, int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        Review review = new Review();
        review.setReviewer(reviewer);
        review.setReviewedClient(client);
        review.setText(text);
        review.setRating(rating);
        review.setReviewDate(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    /**
     * Get all reviews for a restaurant
     */
    public List<Review> getRestaurantReviews(int restaurantId) {
        return reviewRepository.findByReviewedRestaurant_Id(restaurantId);
    }

    /**
     * Get all reviews for a driver
     */
    public List<Review> getDriverReviews(int driverId) {
        return reviewRepository.findByReviewedDriver_Id(driverId);
    }

    /**
     * Get all reviews for a client
     */
    public List<Review> getClientReviews(int clientId) {
        return reviewRepository.findByReviewedClient_Id(clientId);
    }

    /**
     * Get all reviews by a user
     */
    public List<Review> getUserReviews(int reviewerId) {
        return reviewRepository.findByReviewer_Id(reviewerId);
    }

    /**
     * Get average rating for a restaurant
     */
    public Optional<Double> getRestaurantAverageRating(int restaurantId) {
        return reviewRepository.getAverageRatingForRestaurant(restaurantId);
    }

    /**
     * Get average rating for a driver
     */
    public Optional<Double> getDriverAverageRating(int driverId) {
        return reviewRepository.getAverageRatingForDriver(driverId);
    }

    /**
     * Get formatted average rating (returns "N/A" if no reviews)
     */
    public String getFormattedAverageRating(int restaurantId) {
        Optional<Double> avg = getRestaurantAverageRating(restaurantId);
        return avg.map(d -> String.format("%.1f", d)).orElse("N/A");
    }

    /**
     * Delete a review (admin or owner only - should be enforced in controller)
     */
    public void deleteReview(int reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    /**
     * Update a review
     */
    public Review updateReview(int reviewId, String title, String text, int rating) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        review.setTitle(title);
        review.setText(text);
        review.setRating(rating);

        return reviewRepository.save(review);
    }

    /**
     * Get restaurant review statistics
     */
    public RestaurantReviewStats getRestaurantReviewStats(int restaurantId) {
        List<Review> reviews = getRestaurantReviews(restaurantId);

        RestaurantReviewStats stats = new RestaurantReviewStats();
        stats.setTotalReviews(reviews.size());

        if (reviews.isEmpty()) {
            stats.setAverageRating(0.0);
            stats.setFiveStarReviews(0);
            stats.setRecentReviews(0);
            stats.setStarDistribution(Arrays.asList(0, 0, 0, 0, 0));
            return stats;
        }

        // Calculate average rating
        double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        stats.setAverageRating(avgRating);

        // Count 5-star reviews
        long fiveStarCount = reviews.stream()
                .filter(r -> r.getRating() == 5)
                .count();
        stats.setFiveStarReviews((int) fiveStarCount);

        // Count recent reviews (this month)
        LocalDateTime startOfMonth = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth());
        long recentCount = reviews.stream()
                .filter(r -> r.getReviewDate().isAfter(startOfMonth))
                .count();
        stats.setRecentReviews((int) recentCount);

        // Star distribution
        List<Integer> distribution = Arrays.asList(0, 0, 0, 0, 0);
        for (Review review : reviews) {
            int rating = review.getRating();
            if (rating >= 1 && rating <= 5) {
                distribution.set(rating - 1, distribution.get(rating - 1) + 1);
            }
        }
        stats.setStarDistribution(distribution);

        return stats;
    }

    /**
     * Restaurant review statistics DTO
     */
    public static class RestaurantReviewStats {
        private int totalReviews;
        private double averageRating;
        private int fiveStarReviews;
        private int recentReviews;
        private List<Integer> starDistribution;

        public int getTotalReviews() {
            return totalReviews;
        }

        public void setTotalReviews(int totalReviews) {
            this.totalReviews = totalReviews;
        }

        public double getAverageRating() {
            return averageRating;
        }

        public void setAverageRating(double averageRating) {
            this.averageRating = averageRating;
        }

        public int getFiveStarReviews() {
            return fiveStarReviews;
        }

        public void setFiveStarReviews(int fiveStarReviews) {
            this.fiveStarReviews = fiveStarReviews;
        }

        public int getRecentReviews() {
            return recentReviews;
        }

        public void setRecentReviews(int recentReviews) {
            this.recentReviews = recentReviews;
        }

        public List<Integer> getStarDistribution() {
            return starDistribution;
        }

        public void setStarDistribution(List<Integer> starDistribution) {
            this.starDistribution = starDistribution;
        }
    }
}
