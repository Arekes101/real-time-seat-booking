package com.example.seatbooking.kafka;

import com.example.seatbooking.config.KafkaTopics;
import com.example.seatbooking.dto.BookingMessage;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.service.BookingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingConsumer {

    private final BookingService bookingService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BookingConsumer(BookingService bookingService, KafkaTemplate<String, Object> kafkaTemplate) {
        this.bookingService = bookingService;
        this.kafkaTemplate = kafkaTemplate;
    }

    /** If anything here fails, Kafka delivers the message again. That is safe, because process() can be repeated. */
    @KafkaListener(topics = KafkaTopics.BOOKINGS, groupId = "booking-service", concurrency = "3",
            properties = "spring.json.value.default.type=com.example.seatbooking.dto.BookingMessage")
    public void processBooking(BookingMessage message) {
        BookingResult result = bookingService.process(message);
        kafkaTemplate.send(KafkaTopics.RESULTS, result.seatId(), result).join();
    }
}
