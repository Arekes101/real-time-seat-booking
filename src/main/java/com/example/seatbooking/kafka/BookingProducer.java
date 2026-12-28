package com.example.seatbooking.kafka;

import com.example.seatbooking.config.KafkaTopics;
import com.example.seatbooking.dto.BookingMessage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BookingProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Uses the seat as the message key, so all requests for one seat go to one partition and are handled in order.
     * Waits for Kafka to confirm, so an accepted request is never silently lost.
     */
    public void send(BookingMessage message) {
        kafkaTemplate.send(KafkaTopics.BOOKINGS, message.seatId(), message).join();
    }
}
