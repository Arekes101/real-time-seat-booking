package com.example.seatbooking.kafka;

import com.example.seatbooking.config.KafkaTopics;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.model.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Logs confirmations. A real system would send an email or text message here. */
@Component
public class NotificationConsumer {

    public static final String LISTENER_ID = "notification-listener";
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(id = LISTENER_ID, topics = KafkaTopics.RESULTS, groupId = "notification-service",
            properties = "spring.json.value.default.type=com.example.seatbooking.dto.BookingResult")
    public void notify(BookingResult result) {
        if (result.status() == BookingStatus.SUCCESS) {
            log.info("Notify {}: seat {} is confirmed", result.userId(), result.seatId());
        }
    }
}
