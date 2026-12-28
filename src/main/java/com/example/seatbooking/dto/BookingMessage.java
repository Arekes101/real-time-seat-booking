package com.example.seatbooking.dto;

/** A booking request on its way through Kafka. The ID stays the same if Kafka delivers it more than once. */
public record BookingMessage(String bookingId, String seatId, String userId) {
}
