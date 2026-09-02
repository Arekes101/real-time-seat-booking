package com.example.seatbooking.kafka;

import com.example.seatbooking.model.Analytics;
import com.example.seatbooking.model.BookingResult;
import com.example.seatbooking.repository.AnalyticsRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class AnalyticsConsumer {

    private final ObjectMapper objectMapper;
    private final AnalyticsRepository analyticsRepository;

    public AnalyticsConsumer(
            ObjectMapper objectMapper,
            AnalyticsRepository analyticsRepository) {

        this.objectMapper = objectMapper;
        this.analyticsRepository = analyticsRepository;
    }

    @KafkaListener(
            topics = "booking-results",
            groupId = "analytics-service"
    )
    public void handleAnalytics(String message) {

        try {

            BookingResult result =
                    objectMapper.readValue(
                            message,
                            BookingResult.class
                    );

            Analytics analytics =
                    analyticsRepository
                            .findById(1L)
                            .orElseGet(() ->
                                    analyticsRepository.save(
                                            new Analytics(1L)
                                    )
                            );

            if (result.getStatus().name().equals("SUCCESS")) {

                analytics.incrementTotalBookings();

                System.out.println(
                        "📊 Analytics: successful booking for "
                                + result.getSeatId()
                );

            } else {

                analytics.incrementFailedBookings();

                System.out.println(
                        "📊 Analytics: failed booking for "
                                + result.getSeatId()
                );
            }

            analyticsRepository.save(analytics);

        } catch (Exception e) {

            System.err.println(
                    "Analytics error: " + e.getMessage()
            );
        }
    }

    public Analytics getStats() {

        return analyticsRepository
                .findById(1L)
                .orElseGet(() ->
                        analyticsRepository.save(
                                new Analytics(1L)
                        )
                );
    }
}