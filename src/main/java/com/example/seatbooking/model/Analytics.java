package com.example.seatbooking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One counted booking. The booking ID is the key, so a repeated message is not counted twice. */
@Entity
@Table(name = "analytics")
public class Analytics {

    @Id
    private String bookingId;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    protected Analytics() {
    }

    public Analytics(String bookingId, BookingStatus status) {
        this.bookingId = bookingId;
        this.status = status;
    }

    public String getBookingId() {
        return bookingId;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
