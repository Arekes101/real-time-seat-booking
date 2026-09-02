package com.example.seatbooking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Analytics {

    @Id
    private Long id;

    private int totalBookings;
    private int failedBookings;

    public Analytics() {
    }

    public Analytics(Long id) {
        this.id = id;
        this.totalBookings = 0;
        this.failedBookings = 0;
    }

    public Long getId() {
        return id;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public int getFailedBookings() {
        return failedBookings;
    }

    public void incrementTotalBookings() {
        totalBookings++;
    }

    public void incrementFailedBookings() {
        failedBookings++;
    }
}