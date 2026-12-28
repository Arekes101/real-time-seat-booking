package com.example.seatbooking.service;

import com.example.seatbooking.dto.BookingMessage;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.model.Booking;
import com.example.seatbooking.model.BookingStatus;
import com.example.seatbooking.repository.BookingRepository;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BookingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public BookingService(SeatRepository seatRepository, BookingRepository bookingRepository) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * Tries to book the seat and stores the outcome in the same database transaction.
     * A message that was already processed gets its first outcome again.
     */
    @Transactional
    public BookingResult process(BookingMessage message) {
        return bookingRepository.findById(message.bookingId())
                .map(BookingResult::from)
                .orElseGet(() -> {
                    int booked = seatRepository.bookSeat(message.seatId(), message.userId(), LocalDateTime.now());
                    BookingStatus status = booked == 1 ? BookingStatus.SUCCESS : BookingStatus.FAILED;
                    return BookingResult.from(bookingRepository.save(
                            new Booking(message.bookingId(), message.seatId(), message.userId(), status)));
                });
    }
}
