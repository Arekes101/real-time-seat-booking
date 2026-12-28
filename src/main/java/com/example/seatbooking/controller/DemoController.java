package com.example.seatbooking.controller;

import com.example.seatbooking.kafka.NotificationConsumer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Pauses notifications to show that Kafka keeps the messages until the consumer returns. Off by default. */
@RestController
@RequestMapping("/demo/notification")
@ConditionalOnProperty("demo.enabled")
public class DemoController {

    private final KafkaListenerEndpointRegistry registry;

    public DemoController(KafkaListenerEndpointRegistry registry) {
        this.registry = registry;
    }

    @PostMapping("/stop")
    public String stop() {
        registry.getListenerContainer(NotificationConsumer.LISTENER_ID).stop();
        return "Notification consumer stopped";
    }

    @PostMapping("/start")
    public String start() {
        registry.getListenerContainer(NotificationConsumer.LISTENER_ID).start();
        return "Notification consumer started";
    }
}
