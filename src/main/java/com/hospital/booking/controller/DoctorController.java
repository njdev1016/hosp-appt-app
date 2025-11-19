package com.hospital.booking.controller;

// Step 29: feat(controller): implement DoctorController

import com.hospital.booking.dto.AvailableDateResponse;
import com.hospital.booking.dto.DoctorRequest;
import com.hospital.booking.dto.DoctorResponse;
import com.hospital.booking.dto.ErrorResponse;
import com.hospital.booking.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping("/newDoctor")
    public ResponseEntity<?> createDoctor(@RequestBody DoctorRequest request) {
        try {
            DoctorResponse response = doctorService.createDoctor(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/allDoctorslist")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        List<DoctorResponse> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/availableDatesByDoctor")
    public ResponseEntity<?> getAvailableDates(@RequestParam("doc") String doctorName) {
        try {
            List<AvailableDateResponse> availableDates = doctorService.getAvailableDates(doctorName);
            return ResponseEntity.ok(availableDates);
        } catch (DoctorService.DoctorNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/deleteDoctor")
    public ResponseEntity<?> deleteDoctor(@RequestParam("doc") String doctorName) {
        try {
            DoctorResponse response = doctorService.deleteDoctor(doctorName);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Doctor not found");
        }
    }
}
