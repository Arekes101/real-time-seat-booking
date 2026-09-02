package com.example.seatbooking.kafka;

import com.example.seatbooking.model.BookingRequest;
import com.example.seatbooking.model.BookingResult;
import com.example.seatbooking.model.BookingStatus;
import com.example.seatbooking.service.BookingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class BookingConsumer {

    private static final String RESULT_TOPIC = "booking-results";

    private final BookingService bookingService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingConsumer(
            BookingService bookingService,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.bookingService = bookingService;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "seat-bookings",
            groupId = "booking-service"
    )
    public void processBooking(String message) {

        try {

            BookingRequest request =
                    objectMapper.readValue(
                            message,
                            BookingRequest.class
                    );

            System.out.println(
                    "\n🎫 Processing booking: Seat="
                            + request.getSeatId()
                            + ", User="
                            + request.getUserId()
            );

            BookingStatus status =
                    bookingService.processBooking(request);

            publishResult(request, status);

            if (status == BookingStatus.SUCCESS) {

                System.out.println(
                        "✅ BOOKING SUCCESSFUL: "
                                + request.getSeatId()
                                + " → "
                                + request.getUserId()
                );

            } else {

                System.out.println(
                        "❌ BOOKING REJECTED: "
                                + request.getSeatId()
                                + " is already booked"
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "❌ Error processing booking: "
                            + e.getMessage()
            );
        }
    }

    private void publishResult(
            BookingRequest request,
            BookingStatus status) {

        try {

            BookingResult result = new BookingResult(
                    request.getSeatId(),
                    request.getUserId(),
                    status
            );

            String resultJson =
                    objectMapper.writeValueAsString(result);

            kafkaTemplate.send(
                    RESULT_TOPIC,
                    request.getSeatId(),
                    resultJson
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to publish booking result",
                    e
            );
        }
    }
}