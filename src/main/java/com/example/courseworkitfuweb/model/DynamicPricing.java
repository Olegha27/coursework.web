package com.example.courseworkitfuweb.model;

import jakarta.persistence.*;

@Entity
@Table(name = "DynamicPricing")
public class DynamicPricing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;
    private double multiplier; // e.g., 1.2 = 20% increase, 0.9 = 10% discount

    @Column(name = "startTime", columnDefinition = "time")
    private String startTime; // HH:mm:ss format

    @Column(name = "endTime", columnDefinition = "time")
    private String endTime; // HH:mm:ss format

    private String daysOfWeek; // "ALL", "WEEKDAYS", "WEEKENDS", or "MON,TUE,WED,THU,FRI"
    private boolean isActive;

    public DynamicPricing() {
        this.isActive = true;
    }

    public DynamicPricing(String name, double multiplier, String startTime, String endTime, String daysOfWeek) {
        this.name = name;
        this.multiplier = multiplier;
        this.startTime = startTime;
        this.endTime = endTime;
        this.daysOfWeek = daysOfWeek;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMultiplier() { return multiplier; }
    public void setMultiplier(double multiplier) { this.multiplier = multiplier; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(String daysOfWeek) { this.daysOfWeek = daysOfWeek; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
