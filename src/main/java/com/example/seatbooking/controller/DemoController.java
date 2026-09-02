package com.example.seatbooking.controller;

import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/demo")
public class DemoController {

    private final KafkaListenerEndpointRegistry registry;

    public DemoController(
            KafkaListenerEndpointRegistry registry) {

        this.registry = registry;
    }

    @PostMapping("/notification/stop")
    public String stopNotificationConsumer() {

        var container =
                registry.getListenerContainer(
                        "notification-listener"
                );

        if (container != null) {
            container.stop();
        }

        return "Notification consumer STOPPED";
    }

    @PostMapping("/notification/start")
    public String startNotificationConsumer() {

        var container =
                registry.getListenerContainer(
                        "notification-listener"
                );

        if (container != null) {
            container.start();
        }

        return "Notification consumer STARTED";
    }
}