package com.hospital.booking.controller;

// Step 42: feat(controller): implement StatisticsController

import com.hospital.booking.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class StatisticsController {

    private final AppointmentService appointmentService;

    public StatisticsController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/statisticsDay")
    public ResponseEntity<List<Map<String, Object>>> getStatisticsByDay() {
        List<Map<String, Object>> statistics = appointmentService.getStatisticsByDay();
        if (statistics.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statisticsDoc")
    public ResponseEntity<List<Map<String, Object>>> getStatisticsByDoctor() {
        List<Map<String, Object>> statistics = appointmentService.getStatisticsByDoctor();
        if (statistics.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(statistics);
    }
}
