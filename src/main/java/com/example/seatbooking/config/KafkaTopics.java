package com.example.seatbooking.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    public static final String BOOKINGS = "seat-bookings";
    public static final String RESULTS = "booking-results";

    @Bean
    NewTopic bookings() {
        return TopicBuilder.name(BOOKINGS).partitions(3).build();
    }

    @Bean
    NewTopic results() {
        return TopicBuilder.name(RESULTS).partitions(3).build();
    }
}
