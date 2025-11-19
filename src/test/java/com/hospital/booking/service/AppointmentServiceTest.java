package com.hospital.booking.service;

// Step 1: test(appointment): add createAppointment service test - FAILING
// Step 7: test(appointment): add validation tests - FAILING
// Step 9: test(appointment): add deleteAppointment test - FAILING
// Step 11: test(appointment): add getAllAppointments test - FAILING
// Step 37: test(statistics): add getStatisticsByDay test - FAILING
// Step 39: test(statistics): add getStatisticsByDoctor test - FAILING

import com.hospital.booking.dto.AppointmentRequest;
import com.hospital.booking.dto.AppointmentResponse;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private AppointmentRequest validRequest;
    private Appointment savedAppointment;

    @BeforeEach
    void setUp() {
        validRequest = new AppointmentRequest("Dr. House", "John Doe", LocalDate.of(2022, 10, 30));
        savedAppointment = new Appointment("dr. house", "john doe", LocalDate.of(2022, 10, 30));
        savedAppointment.setIdApp(1L);
    }

    @Test
    void createAppointment_ValidRequest_ReturnsAppointmentResponse() {
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponse response = appointmentService.createAppointment(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getIdApp());
        assertEquals("dr. house", response.getDoctor());
        assertEquals("john doe", response.getPatient());
        assertEquals(LocalDate.of(2022, 10, 30), response.getDate());
    }

    @Test
    void createAppointment_NullDoctor_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest(null, "John Doe", LocalDate.now());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Doctor field is required", exception.getMessage());
    }

    @Test
    void createAppointment_EmptyDoctor_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest("  ", "John Doe", LocalDate.now());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Doctor field is required", exception.getMessage());
    }

    @Test
    void createAppointment_NullPatient_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest("Dr. House", null, LocalDate.now());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Patient field is required", exception.getMessage());
    }

    @Test
    void createAppointment_EmptyPatient_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest("Dr. House", "", LocalDate.now());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Patient field is required", exception.getMessage());
    }

    @Test
    void createAppointment_NullDate_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest("Dr. House", "John Doe", null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Date field is required", exception.getMessage());
    }

    @Test
    void createAppointment_DoctorIsDirector_ThrowsException() {
        AppointmentRequest request = new AppointmentRequest("director", "John Doe", LocalDate.now());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(request));
        assertEquals("Cannot set appointments for director", exception.getMessage());
    }

    @Test
    void createAppointment_ConvertsNamesToLowercase() {
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponse response = appointmentService.createAppointment(validRequest);

        assertEquals("dr. house", response.getDoctor());
        assertEquals("john doe", response.getPatient());
    }

    @Test
    void deleteAppointment_ExistingId_ReturnsDeletedAppointment() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));

        AppointmentResponse response = appointmentService.deleteAppointment(1L);

        assertNotNull(response);
        assertEquals(1L, response.getIdApp());
        verify(appointmentRepository).delete(savedAppointment);
    }

    @Test
    void deleteAppointment_NonExistingId_ThrowsException() {
        when(appointmentRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> appointmentService.deleteAppointment(999L));
        assertEquals("The appointment does not exists or was already cancelled", exception.getMessage());
    }

    @Test
    void getAllAppointments_ReturnsListOfAppointments() {
        Appointment appointment2 = new Appointment("lea wong", "jane doe", LocalDate.of(2022, 11, 1));
        appointment2.setIdApp(2L);
        when(appointmentRepository.findAll()).thenReturn(Arrays.asList(savedAppointment, appointment2));

        List<AppointmentResponse> responses = appointmentService.getAllAppointments();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getIdApp());
        assertEquals(2L, responses.get(1).getIdApp());
    }

    @Test
    void getAllAppointments_EmptyList_ReturnsEmptyList() {
        when(appointmentRepository.findAll()).thenReturn(Arrays.asList());

        List<AppointmentResponse> responses = appointmentService.getAllAppointments();

        assertTrue(responses.isEmpty());
    }

    @Test
    void getStatisticsByDay_ReturnsStatistics() {
        Object[] stat1 = {LocalDate.of(2022, 10, 15), 2L};
        Object[] stat2 = {LocalDate.of(2022, 10, 16), 1L};
        when(appointmentRepository.countAppointmentsByDate()).thenReturn(Arrays.asList(stat1, stat2));

        List<Map<String, Object>> statistics = appointmentService.getStatisticsByDay();

        assertEquals(2, statistics.size());
    }

    @Test
    void getStatisticsByDoctor_ReturnsStatistics() {
        Object[] stat1 = {"dr. house", 3L};
        Object[] stat2 = {"lea wong", 2L};
        when(appointmentRepository.countAppointmentsByDoctor()).thenReturn(Arrays.asList(stat1, stat2));

        List<Map<String, Object>> statistics = appointmentService.getStatisticsByDoctor();

        assertEquals(2, statistics.size());
    }

    @Test
    void transferAppointmentsToDirector_TransfersAllAppointments() {
        Appointment apt1 = new Appointment("dr. house", "patient1", LocalDate.now());
        Appointment apt2 = new Appointment("dr. house", "patient2", LocalDate.now());
        when(appointmentRepository.findByDoctor("dr. house")).thenReturn(Arrays.asList(apt1, apt2));

        appointmentService.transferAppointmentsToDirector("dr. house");

        assertEquals("director", apt1.getDoctor());
        assertEquals("director", apt2.getDoctor());
        verify(appointmentRepository).saveAll(Arrays.asList(apt1, apt2));
    }
}
