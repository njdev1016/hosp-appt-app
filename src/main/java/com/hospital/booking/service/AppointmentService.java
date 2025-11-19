package com.hospital.booking.service;

// Step 6: feat(service): implement createAppointment
// Step 8: feat(service): add appointment validation
// Step 10: feat(service): implement deleteAppointment
// Step 12: feat(service): implement getAllAppointments
// Step 32: feat(service): implement transferAppointmentsToDirector
// Step 35: feat(service): add director restriction to createAppointment
// Step 38: feat(service): implement getStatisticsByDay
// Step 40: feat(service): implement getStatisticsByDoctor

import com.hospital.booking.dto.AppointmentRequest;
import com.hospital.booking.dto.AppointmentResponse;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public AppointmentResponse createAppointment(AppointmentRequest request) {
        validateAppointmentRequest(request);

        if ("director".equalsIgnoreCase(request.doctor().trim())) {
            throw new IllegalArgumentException("Cannot set appointments for director");
        }

        Appointment appointment = new Appointment(
                request.doctor().trim().toLowerCase(),
                request.patient().trim().toLowerCase(),
                request.date()
        );

        Appointment saved = appointmentRepository.save(appointment);
        return toResponse(saved);
    }

    public AppointmentResponse deleteAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The appointment does not exists or was already cancelled"));

        AppointmentResponse response = toResponse(appointment);
        appointmentRepository.delete(appointment);
        return response;
    }

    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorName) {
        return appointmentRepository.findByDoctor(doctorName.toLowerCase());
    }

    @Transactional
    public void transferAppointmentsToDirector(String fromDoctor) {
        List<Appointment> appointments = appointmentRepository.findByDoctor(fromDoctor.toLowerCase());
        for (Appointment appointment : appointments) {
            appointment.setDoctor("director");
        }
        appointmentRepository.saveAll(appointments);
    }

    @Transactional
    public void deleteAppointmentsByDoctor(String doctorName) {
        appointmentRepository.deleteByDoctor(doctorName.toLowerCase());
    }

    public List<Map<String, Object>> getStatisticsByDay() {
        List<Object[]> results = appointmentRepository.countAppointmentsByDate();
        return results.stream()
                .map(row -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put(row[0].toString(), row[1]);
                    return map;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getStatisticsByDoctor() {
        List<Object[]> results = appointmentRepository.countAppointmentsByDoctor();
        return results.stream()
                .map(row -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put((String) row[0], row[1]);
                    return map;
                })
                .collect(Collectors.toList());
    }

    private void validateAppointmentRequest(AppointmentRequest request) {
        if (request.doctor() == null || request.doctor().trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor field is required");
        }
        if (request.patient() == null || request.patient().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient field is required");
        }
        if (request.date() == null) {
            throw new IllegalArgumentException("Date field is required");
        }
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getIdApp(),
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDate()
        );
    }
}
