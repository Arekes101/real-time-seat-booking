package com.example.seatbooking.kafka;

import com.example.seatbooking.config.KafkaTopics;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.service.AnalyticsService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsConsumer {

    private final AnalyticsService analyticsService;

    public AnalyticsConsumer(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @KafkaListener(topics = KafkaTopics.RESULTS, groupId = "analytics-service",
            properties = "spring.json.value.default.type=com.example.seatbooking.dto.BookingResult")
    public void record(BookingResult result) {
        analyticsService.record(result);
    }
}
