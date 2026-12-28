package com.example.seatbooking.controller;

import com.example.seatbooking.dto.BookingMessage;
import com.example.seatbooking.dto.BookingRequest;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.dto.BookingStats;
import com.example.seatbooking.kafka.BookingProducer;
import com.example.seatbooking.repository.BookingRepository;
import com.example.seatbooking.repository.SeatRepository;
import com.example.seatbooking.service.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/book")
public class BookingController {

    private final BookingProducer bookingProducer;
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final AnalyticsService analyticsService;

    public BookingController(BookingProducer bookingProducer, BookingRepository bookingRepository,
                             SeatRepository seatRepository, AnalyticsService analyticsService) {
        this.bookingProducer = bookingProducer;
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.analyticsService = analyticsService;
    }

    /** Accepts the request and answers at once. The outcome is at GET /book/{bookingId}. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BookingMessage book(@Valid @RequestBody BookingRequest request) {
        if (!seatRepository.existsById(request.seatId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Seat " + request.seatId() + " does not exist");
        }
        BookingMessage message =
                new BookingMessage(UUID.randomUUID().toString(), request.seatId(), request.userId());
        bookingProducer.send(message);
        return message;
    }

    /** Answers 404 until the booking has been processed. */
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResult> result(@PathVariable String bookingId) {
        return ResponseEntity.of(bookingRepository.findById(bookingId).map(BookingResult::from));
    }

    @GetMapping("/stats")
    public BookingStats stats() {
        return analyticsService.stats();
    }
}
