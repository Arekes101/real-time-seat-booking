package com.example.seatbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookingRequest(
        @NotBlank @Pattern(regexp = "[0-9]{1,2}[A-Z]", message = "must look like 3A") String seatId,
        @NotBlank @Size(max = 50) String userId) {
}
