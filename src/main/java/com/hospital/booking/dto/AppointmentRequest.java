package com.hospital.booking.dto;

// Step 2: feat(dto): create AppointmentRequest record

import java.time.LocalDate;

public record AppointmentRequest(
        String doctor,
        String patient,
        LocalDate date
) {
}
