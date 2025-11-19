package com.hospital.booking.controller;

// Step 28: test(doctor): add DoctorController unit tests - FAILING

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.booking.dto.AvailableDateResponse;
import com.hospital.booking.dto.DoctorRequest;
import com.hospital.booking.dto.DoctorResponse;
import com.hospital.booking.service.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorController.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DoctorService doctorService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void createDoctor_ValidRequest_ReturnsOk() throws Exception {
        DoctorRequest request = new DoctorRequest("Lea Wong");
        DoctorResponse response = new DoctorResponse(1L, "lea wong");

        when(doctorService.createDoctor(any(DoctorRequest.class))).thenReturn(response);

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.doctorName").value("lea wong"));
    }

    @Test
    void createDoctor_NullDoctorName_ReturnsBadRequest() throws Exception {
        DoctorRequest request = new DoctorRequest(null);

        when(doctorService.createDoctor(any(DoctorRequest.class)))
                .thenThrow(new IllegalArgumentException("Doctor name is required"));

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor name is required"));
    }

    @Test
    void createDoctor_DoctorAlreadyExists_ReturnsBadRequest() throws Exception {
        DoctorRequest request = new DoctorRequest("Lea Wong");

        when(doctorService.createDoctor(any(DoctorRequest.class)))
                .thenThrow(new IllegalArgumentException("Doctor already exists"));

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor already exists"));
    }

    @Test
    void createDoctor_NameIsDirector_ReturnsBadRequest() throws Exception {
        DoctorRequest request = new DoctorRequest("director");

        when(doctorService.createDoctor(any(DoctorRequest.class)))
                .thenThrow(new IllegalArgumentException("Cannot create doctor with name 'director'"));

        mockMvc.perform(post("/newDoctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot create doctor with name 'director'"));
    }

    @Test
    void getAllDoctors_WithDoctors_ReturnsOk() throws Exception {
        DoctorResponse response1 = new DoctorResponse(1L, "lea wong");
        DoctorResponse response2 = new DoctorResponse(2L, "pamela upperson");

        when(doctorService.getAllDoctors()).thenReturn(Arrays.asList(response1, response2));

        mockMvc.perform(get("/allDoctorslist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorName").value("lea wong"))
                .andExpect(jsonPath("$[1].doctorName").value("pamela upperson"));
    }

    @Test
    void getAllDoctors_NoDoctors_ReturnsNoContent() throws Exception {
        when(doctorService.getAllDoctors()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/allDoctorslist"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAvailableDates_DoctorExists_ReturnsOk() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        AvailableDateResponse date1 = new AvailableDateResponse(tomorrow, false);
        AvailableDateResponse date2 = new AvailableDateResponse(tomorrow.plusDays(1), true);

        when(doctorService.getAvailableDates("lea wong")).thenReturn(Arrays.asList(date1, date2));

        mockMvc.perform(get("/availableDatesByDoctor")
                        .param("doc", "lea wong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].booked").value(false))
                .andExpect(jsonPath("$[1].booked").value(true));
    }

    @Test
    void getAvailableDates_DoctorNotExists_ReturnsNotFound() throws Exception {
        when(doctorService.getAvailableDates("unknown"))
                .thenThrow(new DoctorService.DoctorNotFoundException("Doctor not found"));

        mockMvc.perform(get("/availableDatesByDoctor")
                        .param("doc", "unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteDoctor_DoctorExists_ReturnsOk() throws Exception {
        DoctorResponse response = new DoctorResponse(1L, "lea wong");

        when(doctorService.deleteDoctor("lea wong")).thenReturn(response);

        mockMvc.perform(delete("/deleteDoctor")
                        .param("doc", "lea wong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.doctorName").value("lea wong"));
    }

    @Test
    void deleteDoctor_DoctorNotExists_ReturnsBadRequest() throws Exception {
        when(doctorService.deleteDoctor("unknown"))
                .thenThrow(new IllegalArgumentException("Doctor not found"));

        mockMvc.perform(delete("/deleteDoctor")
                        .param("doc", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Doctor not found"));
    }
}
