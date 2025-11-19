package com.hospital.booking.controller;

// Step 30: test(doctor): add DoctorController IT with Testcontainers - FAILING
// Step 36: test(doctor): add transfer logic IT - FAILING

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.booking.dto.DoctorRequest;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.entity.Doctor;
import com.hospital.booking.repository.AppointmentRepository;
import com.hospital.booking.repository.DoctorRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class DoctorControllerIT {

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
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        doctorRepository.deleteAll();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createDoctor_ValidRequest_SavesAndReturnsDoctor() throws Exception {
        DoctorRequest request = new DoctorRequest("Lea Wong");

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.doctorName").value("lea wong"));

        assertEquals(1, doctorRepository.count());
    }

    @Test
    void createDoctor_NullDoctorName_ReturnsBadRequest() throws Exception {
        DoctorRequest request = new DoctorRequest(null);

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor name is required"));
    }

    @Test
    void createDoctor_DoctorAlreadyExists_ReturnsBadRequest() throws Exception {
        doctorRepository.save(new Doctor("lea wong"));
        DoctorRequest request = new DoctorRequest("Lea Wong");

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor already exists"));
    }

    @Test
    void createDoctor_NameIsDirector_ReturnsBadRequest() throws Exception {
        DoctorRequest request = new DoctorRequest("director");

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot create doctor with name 'director'"));
    }

    @Test
    void getAllDoctors_WithDoctors_ReturnsDoctors() throws Exception {
        doctorRepository.save(new Doctor("lea wong"));
        doctorRepository.save(new Doctor("pamela upperson"));

        mockMvc.perform(get("/allDoctorslist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorName").value("lea wong"))
                .andExpect(jsonPath("$[1].doctorName").value("pamela upperson"));
    }

    @Test
    void getAllDoctors_NoDoctors_ReturnsNoContent() throws Exception {
        mockMvc.perform(get("/allDoctorslist"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAvailableDates_DoctorExists_ReturnsFourDates() throws Exception {
        doctorRepository.save(new Doctor("lea wong"));

        mockMvc.perform(get("/availableDatesByDoctor")
                        .param("doc", "lea wong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].booked").value(false));
    }

    @Test
    void getAvailableDates_DoctorNotExists_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/availableDatesByDoctor")
                        .param("doc", "unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAvailableDates_WithBookedAppointment_ShowsBookedStatus() throws Exception {
        doctorRepository.save(new Doctor("lea wong"));
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        appointmentRepository.save(new Appointment("lea wong", "patient", tomorrow));

        mockMvc.perform(get("/availableDatesByDoctor")
                        .param("doc", "lea wong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].booked").value(true));
    }

    @Test
    void deleteDoctor_DoctorExists_TransfersAppointmentsToDirector() throws Exception {
        doctorRepository.save(new Doctor("lea wong"));
        appointmentRepository.save(new Appointment("lea wong", "patient1", LocalDate.now()));
        appointmentRepository.save(new Appointment("lea wong", "patient2", LocalDate.now().plusDays(1)));

        mockMvc.perform(delete("/deleteDoctor")
                        .param("doc", "lea wong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorName").value("lea wong"));

        assertTrue(doctorRepository.findByDoctorName("lea wong").isEmpty());
        assertTrue(doctorRepository.findByDoctorName("director").isPresent());
        assertEquals(2, appointmentRepository.findByDoctor("director").size());
    }

    @Test
    void deleteDoctor_Director_DeletesAllAppointments() throws Exception {
        doctorRepository.save(new Doctor("director"));
        appointmentRepository.save(new Appointment("director", "patient1", LocalDate.now()));
        appointmentRepository.save(new Appointment("director", "patient2", LocalDate.now()));

        mockMvc.perform(delete("/deleteDoctor")
                        .param("doc", "director"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorName").value("director"));

        assertTrue(doctorRepository.findByDoctorName("director").isEmpty());
        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void deleteDoctor_DoctorNotExists_ReturnsBadRequest() throws Exception {
        mockMvc.perform(delete("/deleteDoctor")
                        .param("doc", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Doctor not found"));
    }
}
