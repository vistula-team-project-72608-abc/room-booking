package com.example.booking.room;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Data the client sends to create or change a room. */
public record RoomRequest(
        @NotBlank @Size(max = 60) String name,
        @NotNull @Min(1) @Max(1000) Integer capacity) {
}
