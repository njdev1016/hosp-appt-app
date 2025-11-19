package com.hospital.booking.dto;

// Step 3: feat(dto): create AppointmentResponse record

import java.time.LocalDate;

public record AppointmentResponse(
        Long idApp,
        String doctor,
        String patient,
        LocalDate date
) {
}
