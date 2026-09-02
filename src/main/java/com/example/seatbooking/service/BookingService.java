package com.example.seatbooking.service;

import com.example.seatbooking.model.Booking;
import com.example.seatbooking.model.BookingRequest;
import com.example.seatbooking.model.BookingStatus;
import com.example.seatbooking.model.SeatStatus;
import com.example.seatbooking.repository.BookingRepository;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BookingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public BookingService(
            SeatRepository seatRepository,
            BookingRepository bookingRepository) {

        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public BookingStatus processBooking(BookingRequest request) {

        int updatedRows = seatRepository.bookSeat(
                request.getSeatId(),
                request.getUserId(),
                SeatStatus.BOOKED,
                LocalDateTime.now()
        );

        BookingStatus status =
                updatedRows == 1
                        ? BookingStatus.SUCCESS
                        : BookingStatus.FAILED;

        Booking booking = new Booking(
                request.getSeatId(),
                request.getUserId(),
                status
        );

        bookingRepository.save(booking);

        return status;
    }
}