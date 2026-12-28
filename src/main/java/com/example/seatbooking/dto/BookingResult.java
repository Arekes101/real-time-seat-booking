package com.example.seatbooking.dto;

import com.example.seatbooking.model.Booking;
import com.example.seatbooking.model.BookingStatus;

public record BookingResult(String bookingId, String seatId, String userId, BookingStatus status) {

    public static BookingResult from(Booking booking) {
        return new BookingResult(booking.getId(), booking.getSeatId(), booking.getUserId(), booking.getStatus());
    }
}
