package com.hospital.booking.dto;

// Step 26: feat(dto): create AvailableDateResponse record

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public record AvailableDateResponse(
        @JsonProperty("availabletime") LocalDate availableTime,
        boolean booked
) {
}
