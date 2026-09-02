package com.example.seatbooking.model;

public class BookingResult {

    private String seatId;
    private String userId;
    private BookingStatus status;

    public BookingResult() {
    }

    public BookingResult(
            String seatId,
            String userId,
            BookingStatus status) {

        this.seatId = seatId;
        this.userId = userId;
        this.status = status;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getUserId() {
        return userId;
    }

    public BookingStatus getStatus() {
        return status;
    }
}