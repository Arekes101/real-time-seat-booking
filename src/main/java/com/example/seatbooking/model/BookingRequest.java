package com.example.seatbooking.model;

public class BookingRequest {

    private String seatId;
    private String userId;

    public BookingRequest() {
    }

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}