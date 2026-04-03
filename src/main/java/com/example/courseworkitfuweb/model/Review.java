package com.example.courseworkitfuweb.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Review")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private String text;
    private int rating; // 1-5 stars
    private LocalDateTime reviewDate;

    @ManyToOne
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @ManyToOne
    @JoinColumn(name = "reviewedRestaurant_id")
    private Restaurant reviewedRestaurant;

    @ManyToOne
    @JoinColumn(name = "reviewedDriver_id")
    private Driver reviewedDriver;

    @ManyToOne
    @JoinColumn(name = "reviewedClient_id")
    private Client reviewedClient;

    public Review() {
    }

    public Review(String text, int rating, User reviewer) {
        this.text = text;
        this.rating = rating;
        this.reviewer = reviewer;
        this.reviewDate = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getRating() { return rating; }
    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public LocalDateTime getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDateTime reviewDate) { this.reviewDate = reviewDate; }

    public User getReviewer() { return reviewer; }
    public void setReviewer(User reviewer) { this.reviewer = reviewer; }

    public Restaurant getReviewedRestaurant() { return reviewedRestaurant; }
    public void setReviewedRestaurant(Restaurant reviewedRestaurant) { this.reviewedRestaurant = reviewedRestaurant; }

    public Driver getReviewedDriver() { return reviewedDriver; }
    public void setReviewedDriver(Driver reviewedDriver) { this.reviewedDriver = reviewedDriver; }

    public Client getReviewedClient() { return reviewedClient; }
    public void setReviewedClient(Client reviewedClient) { this.reviewedClient = reviewedClient; }
}
