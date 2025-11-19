package com.hospital.booking.controller;

// Step 16: test(appointment): add AppointmentController IT with Testcontainers - FAILING

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hospital.booking.dto.AppointmentRequest;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AppointmentControllerIT {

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

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void createAppointment_ValidRequest_SavesAndReturnsAppointment() throws Exception {
        AppointmentRequest request = new AppointmentRequest("Dr. House", "John Doe", LocalDate.of(2022, 10, 30));

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idApp").exists())
                .andExpect(jsonPath("$.doctor").value("dr. house"))
                .andExpect(jsonPath("$.patient").value("john doe"))
                .andExpect(jsonPath("$.date").value("2022-10-30"));

        assertEquals(1, appointmentRepository.count());
    }

    @Test
    void createAppointment_NullDoctor_ReturnsBadRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest(null, "John Doe", LocalDate.now());

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor field is required"));
    }

    @Test
    void createAppointment_EmptyPatient_ReturnsBadRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest("Dr. House", "  ", LocalDate.now());

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Patient field is required"));
    }

    @Test
    void createAppointment_DirectorDoctor_ReturnsBadRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest("director", "John Doe", LocalDate.now());

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot set appointments for director"));
    }

    @Test
    void deleteAppointment_ExistingId_DeletesAndReturnsAppointment() throws Exception {
        Appointment appointment = new Appointment("dr. house", "john doe", LocalDate.of(2022, 10, 30));
        appointment = appointmentRepository.save(appointment);

        mockMvc.perform(delete("/deleteAppointment")
                        .param("id", appointment.getIdApp().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idApp").value(appointment.getIdApp()))
                .andExpect(jsonPath("$.doctor").value("dr. house"));

        assertTrue(appointmentRepository.findById(appointment.getIdApp()).isEmpty());
    }

    @Test
    void deleteAppointment_NonExistingId_ReturnsBadRequest() throws Exception {
        mockMvc.perform(delete("/deleteAppointment")
                        .param("id", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The appointment does not exists or was already cancelled"));
    }

    @Test
    void getAllAppointments_WithAppointments_ReturnsAppointments() throws Exception {
        Appointment appointment1 = new Appointment("dr. house", "john doe", LocalDate.of(2022, 10, 30));
        Appointment appointment2 = new Appointment("lea wong", "jane doe", LocalDate.of(2022, 11, 1));
        appointmentRepository.save(appointment1);
        appointmentRepository.save(appointment2);

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctor").value("dr. house"))
                .andExpect(jsonPath("$[1].doctor").value("lea wong"));
    }

    @Test
    void getAllAppointments_NoAppointments_ReturnsNoContent() throws Exception {
        mockMvc.perform(get("/appointments"))
                .andExpect(status().isNoContent());
    }
}
