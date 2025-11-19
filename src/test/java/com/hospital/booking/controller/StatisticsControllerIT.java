package com.hospital.booking.controller;

// Step 43: test(statistics): add StatisticsController IT with Testcontainers - FAILING

import com.hospital.booking.entity.Appointment;
import com.hospital.booking.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class StatisticsControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
    }

    @Test
    void getStatisticsByDay_WithAppointments_ReturnsStatistics() throws Exception {
        LocalDate date1 = LocalDate.of(2022, 10, 15);
        LocalDate date2 = LocalDate.of(2022, 10, 16);

        appointmentRepository.save(new Appointment("dr. house", "patient1", date1));
        appointmentRepository.save(new Appointment("lea wong", "patient2", date1));
        appointmentRepository.save(new Appointment("dr. house", "patient3", date2));

        mockMvc.perform(get("/statisticsDay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getStatisticsByDay_NoAppointments_ReturnsNoContent() throws Exception {
        mockMvc.perform(get("/statisticsDay"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getStatisticsByDoctor_WithAppointments_ReturnsStatistics() throws Exception {
        LocalDate date = LocalDate.of(2022, 10, 15);

        appointmentRepository.save(new Appointment("dr. house", "patient1", date));
        appointmentRepository.save(new Appointment("dr. house", "patient2", date));
        appointmentRepository.save(new Appointment("lea wong", "patient3", date));

        mockMvc.perform(get("/statisticsDoc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getStatisticsByDoctor_NoAppointments_ReturnsNoContent() throws Exception {
        mockMvc.perform(get("/statisticsDoc"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getStatisticsByDoctor_IncludesDirectorAppointments() throws Exception {
        LocalDate date = LocalDate.of(2022, 10, 15);

        appointmentRepository.save(new Appointment("director", "patient1", date));
        appointmentRepository.save(new Appointment("lea wong", "patient2", date));

        mockMvc.perform(get("/statisticsDoc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
