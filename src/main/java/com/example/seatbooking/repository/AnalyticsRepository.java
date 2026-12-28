package com.example.seatbooking.repository;

import com.example.seatbooking.model.Analytics;
import com.example.seatbooking.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyticsRepository extends JpaRepository<Analytics, String> {

    long countByStatus(BookingStatus status);
}
