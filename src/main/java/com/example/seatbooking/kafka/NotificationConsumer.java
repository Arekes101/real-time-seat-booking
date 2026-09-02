package com.example.seatbooking.kafka;

import com.example.seatbooking.model.BookingResult;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class NotificationConsumer {

    private final ObjectMapper objectMapper;

    public NotificationConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            id = "notification-listener",
            topics = "booking-results",
            groupId = "notification-service"
    )
    public void handleNotification(String message) {

        try {

            BookingResult result =
                    objectMapper.readValue(
                            message,
                            BookingResult.class
                    );

            if (result.getStatus().name().equals("SUCCESS")) {

                System.out.println("\n📩 NOTIFICATION");

                System.out.println(
                        "Notify " + result.getUserId()
                                + ": Seat "
                                + result.getSeatId()
                                + " confirmed!"
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Notification error: "
                            + e.getMessage()
            );
        }
    }
}