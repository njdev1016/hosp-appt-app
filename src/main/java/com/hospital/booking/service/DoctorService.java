package com.hospital.booking.service;

// Step 22: feat(service): implement createDoctor
// Step 24: feat(service): implement getAllDoctors
// Step 27: feat(service): implement getAvailableDates
// Step 33: feat(service): implement deleteDoctor with transfer

import com.hospital.booking.dto.AvailableDateResponse;
import com.hospital.booking.dto.DoctorRequest;
import com.hospital.booking.dto.DoctorResponse;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.entity.Doctor;
import com.hospital.booking.repository.AppointmentRepository;
import com.hospital.booking.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentService appointmentService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         AppointmentService appointmentService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.appointmentService = appointmentService;
    }

    public DoctorResponse createDoctor(DoctorRequest request) {
        validateDoctorRequest(request);

        String doctorName = request.doctorName().trim().toLowerCase();

        if ("director".equals(doctorName)) {
            throw new IllegalArgumentException("Cannot create doctor with name 'director'");
        }

        if (doctorRepository.existsByDoctorName(doctorName)) {
            throw new IllegalArgumentException("Doctor already exists");
        }

        Doctor doctor = new Doctor(doctorName);
        Doctor saved = doctorRepository.save(doctor);
        return toResponse(saved);
    }

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<AvailableDateResponse> getAvailableDates(String doctorName) {
        String normalizedName = doctorName.trim().toLowerCase();

        if (!doctorRepository.existsByDoctorName(normalizedName)) {
            throw new DoctorNotFoundException("Doctor not found");
        }

        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(3);

        List<Appointment> existingAppointments = appointmentRepository
                .findByDoctorAndDateBetween(normalizedName, startDate, endDate);

        Set<LocalDate> bookedDates = existingAppointments.stream()
                .map(Appointment::getDate)
                .collect(Collectors.toSet());

        List<AvailableDateResponse> availableDates = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            LocalDate date = startDate.plusDays(i);
            boolean isBooked = bookedDates.contains(date);
            availableDates.add(new AvailableDateResponse(date, isBooked));
        }

        return availableDates;
    }

    @Transactional
    public DoctorResponse deleteDoctor(String doctorName) {
        String normalizedName = doctorName.trim().toLowerCase();

        Doctor doctor = doctorRepository.findByDoctorName(normalizedName)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        DoctorResponse response = toResponse(doctor);

        if ("director".equals(normalizedName)) {
            appointmentService.deleteAppointmentsByDoctor("director");
        } else {
            if (!doctorRepository.existsByDoctorName("director")) {
                Doctor director = new Doctor("director");
                doctorRepository.save(director);
            }
            appointmentService.transferAppointmentsToDirector(normalizedName);
        }

        doctorRepository.delete(doctor);
        return response;
    }

    private void validateDoctorRequest(DoctorRequest request) {
        if (request.doctorName() == null || request.doctorName().trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name is required");
        }
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(doctor.getId(), doctor.getDoctorName());
    }

    public static class DoctorNotFoundException extends RuntimeException {
        public DoctorNotFoundException(String message) {
            super(message);
        }
    }
}
