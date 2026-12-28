package com.example.seatbooking.service;

import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.dto.BookingStats;
import com.example.seatbooking.model.Analytics;
import com.example.seatbooking.model.BookingStatus;
import com.example.seatbooking.repository.AnalyticsRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    public void record(BookingResult result) {
        analyticsRepository.save(new Analytics(result.bookingId(), result.status()));
    }

    public BookingStats stats() {
        return new BookingStats(analyticsRepository.countByStatus(BookingStatus.SUCCESS),
                analyticsRepository.countByStatus(BookingStatus.FAILED));
    }
}
