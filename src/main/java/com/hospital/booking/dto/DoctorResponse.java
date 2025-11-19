package com.hospital.booking.dto;

// Step 19: feat(dto): create DoctorResponse record

public record DoctorResponse(
        Long id,
        String doctorName
) {
}
