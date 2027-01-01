package com.example.booking.reservation;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Data the client sends to create a booking. Times look like 2027-01-15T10:00. */
public record BookingRequest(
        @NotNull Long roomId,
        @NotBlank @Size(max = 80) String customerName,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime) {
}
