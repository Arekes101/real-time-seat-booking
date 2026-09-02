package com.example.seatbooking.controller;

import com.example.seatbooking.kafka.AnalyticsConsumer;
import com.example.seatbooking.kafka.BookingProducer;
import com.example.seatbooking.model.Analytics;
import com.example.seatbooking.model.BookingRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/book")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingProducer bookingProducer;
    private final AnalyticsConsumer analyticsConsumer;

    public BookingController(
            BookingProducer bookingProducer,
            AnalyticsConsumer analyticsConsumer) {

        this.bookingProducer = bookingProducer;
        this.analyticsConsumer = analyticsConsumer;
    }

    @PostMapping
    public ResponseEntity<String> book(
            @RequestBody BookingRequest request) {

        bookingProducer.sendBookingRequest(request);

        return ResponseEntity.accepted().body(
                "Booking request received for seat "
                        + request.getSeatId()
        );
    }

    @GetMapping("/stats")
    public Analytics stats() {
        return analyticsConsumer.getStats();
    }
}