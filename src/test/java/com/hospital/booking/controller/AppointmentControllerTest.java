package com.hospital.booking.controller;

// Step 13: test(appointment): add AppointmentController unit tests - FAILING

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hospital.booking.dto.AppointmentRequest;
import com.hospital.booking.dto.AppointmentResponse;
import com.hospital.booking.service.AppointmentService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AppointmentService appointmentService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void createAppointment_ValidRequest_ReturnsOk() throws Exception {
        AppointmentRequest request = new AppointmentRequest("Dr. House", "John Doe", LocalDate.of(2022, 10, 30));
        AppointmentResponse response = new AppointmentResponse(1L, "dr. house", "john doe", LocalDate.of(2022, 10, 30));

        when(appointmentService.createAppointment(any(AppointmentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idApp").value(1))
                .andExpect(jsonPath("$.doctor").value("dr. house"))
                .andExpect(jsonPath("$.patient").value("john doe"));
    }

    @Test
    void createAppointment_InvalidRequest_ReturnsBadRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest(null, "John Doe", LocalDate.now());

        when(appointmentService.createAppointment(any(AppointmentRequest.class)))
                .thenThrow(new IllegalArgumentException("Doctor field is required"));

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Doctor field is required"));
    }

    @Test
    void createAppointment_DirectorDoctor_ReturnsBadRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest("director", "John Doe", LocalDate.now());

        when(appointmentService.createAppointment(any(AppointmentRequest.class)))
                .thenThrow(new IllegalArgumentException("Cannot set appointments for director"));

        mockMvc.perform(post("/setAppointment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot set appointments for director"));
    }

    @Test
    void deleteAppointment_ExistingId_ReturnsOk() throws Exception {
        AppointmentResponse response = new AppointmentResponse(1L, "dr. house", "john doe", LocalDate.of(2022, 10, 30));

        when(appointmentService.deleteAppointment(1L)).thenReturn(response);

        mockMvc.perform(delete("/deleteAppointment")
                        .param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idApp").value(1))
                .andExpect(jsonPath("$.doctor").value("dr. house"));
    }

    @Test
    void deleteAppointment_NonExistingId_ReturnsBadRequest() throws Exception {
        when(appointmentService.deleteAppointment(999L))
                .thenThrow(new IllegalArgumentException("The appointment does not exists or was already cancelled"));

        mockMvc.perform(delete("/deleteAppointment")
                        .param("id", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The appointment does not exists or was already cancelled"));
    }

    @Test
    void getAllAppointments_WithAppointments_ReturnsOk() throws Exception {
        AppointmentResponse response1 = new AppointmentResponse(1L, "dr. house", "john doe", LocalDate.of(2022, 10, 30));
        AppointmentResponse response2 = new AppointmentResponse(2L, "lea wong", "jane doe", LocalDate.of(2022, 11, 1));

        when(appointmentService.getAllAppointments()).thenReturn(Arrays.asList(response1, response2));

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idApp").value(1))
                .andExpect(jsonPath("$[1].idApp").value(2));
    }

    @Test
    void getAllAppointments_NoAppointments_ReturnsNoContent() throws Exception {
        when(appointmentService.getAllAppointments()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isNoContent());
    }
}
