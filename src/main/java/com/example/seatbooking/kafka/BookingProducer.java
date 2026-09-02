package com.example.seatbooking.kafka;

import com.example.seatbooking.model.BookingRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class BookingProducer {

    private static final String TOPIC = "seat-bookings";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendBookingRequest(BookingRequest request) {

        try {

            String message =
                    objectMapper.writeValueAsString(request);

            // IMPORTANT:
            // seatId is the Kafka message key.
            kafkaTemplate.send(
                    TOPIC,
                    request.getSeatId(),
                    message
            );

            System.out.println(
                    "📤 Booking request sent to Kafka: "
                            + message
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to send booking request",
                    e
            );
        }
    }
}