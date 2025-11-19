package com.hospital.booking.controller;

// Step 41: test(statistics): add StatisticsController unit tests - FAILING

import com.hospital.booking.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatisticsController.class)
class StatisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AppointmentService appointmentService;

    @Test
    void getStatisticsByDay_WithAppointments_ReturnsOk() throws Exception {
        Map<String, Object> stat1 = new LinkedHashMap<>();
        stat1.put("2022-10-15", 2L);
        Map<String, Object> stat2 = new LinkedHashMap<>();
        stat2.put("2022-10-16", 1L);

        when(appointmentService.getStatisticsByDay()).thenReturn(Arrays.asList(stat1, stat2));

        mockMvc.perform(get("/statisticsDay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]['2022-10-15']").value(2))
                .andExpect(jsonPath("$[1]['2022-10-16']").value(1));
    }

    @Test
    void getStatisticsByDay_NoAppointments_ReturnsNoContent() throws Exception {
        when(appointmentService.getStatisticsByDay()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/statisticsDay"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getStatisticsByDoctor_WithAppointments_ReturnsOk() throws Exception {
        Map<String, Object> stat1 = new LinkedHashMap<>();
        stat1.put("dr. house", 3L);
        Map<String, Object> stat2 = new LinkedHashMap<>();
        stat2.put("lea wong", 2L);

        when(appointmentService.getStatisticsByDoctor()).thenReturn(Arrays.asList(stat1, stat2));

        mockMvc.perform(get("/statisticsDoc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]['dr. house']").value(3))
                .andExpect(jsonPath("$[1]['lea wong']").value(2));
    }

    @Test
    void getStatisticsByDoctor_NoAppointments_ReturnsNoContent() throws Exception {
        when(appointmentService.getStatisticsByDoctor()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/statisticsDoc"))
                .andExpect(status().isNoContent());
    }
}
