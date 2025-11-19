package com.hospital.booking.service;

// Step 17: test(doctor): add createDoctor service test - FAILING
// Step 23: test(doctor): add getAllDoctors test - FAILING
// Step 25: test(doctor): add getAvailableDates test - FAILING
// Step 31: test(doctor): add deleteDoctor transfer test - FAILING
// Step 34: test(doctor): add director deletion test - FAILING

import com.hospital.booking.dto.AvailableDateResponse;
import com.hospital.booking.dto.DoctorRequest;
import com.hospital.booking.dto.DoctorResponse;
import com.hospital.booking.entity.Appointment;
import com.hospital.booking.entity.Doctor;
import com.hospital.booking.repository.AppointmentRepository;
import com.hospital.booking.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AppointmentService appointmentService;

    private DoctorService doctorService;

    private Doctor savedDoctor;

    @BeforeEach
    void setUp() {
        doctorService = new DoctorService(doctorRepository, appointmentRepository, appointmentService);
        savedDoctor = new Doctor("lea wong");
        savedDoctor.setId(1L);
    }

    @Test
    void createDoctor_ValidRequest_ReturnsDoctorResponse() {
        DoctorRequest request = new DoctorRequest("Lea Wong");
        when(doctorRepository.existsByDoctorName("lea wong")).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(savedDoctor);

        DoctorResponse response = doctorService.createDoctor(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("lea wong", response.getDoctorName());
    }

    @Test
    void createDoctor_NullDoctorName_ThrowsException() {
        DoctorRequest request = new DoctorRequest(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.createDoctor(request));
        assertEquals("Doctor name is required", exception.getMessage());
    }

    @Test
    void createDoctor_EmptyDoctorName_ThrowsException() {
        DoctorRequest request = new DoctorRequest("   ");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.createDoctor(request));
        assertEquals("Doctor name is required", exception.getMessage());
    }

    @Test
    void createDoctor_DoctorAlreadyExists_ThrowsException() {
        DoctorRequest request = new DoctorRequest("Lea Wong");
        when(doctorRepository.existsByDoctorName("lea wong")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.createDoctor(request));
        assertEquals("Doctor already exists", exception.getMessage());
    }

    @Test
    void createDoctor_NameIsDirector_ThrowsException() {
        DoctorRequest request = new DoctorRequest("director");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.createDoctor(request));
        assertEquals("Cannot create doctor with name 'director'", exception.getMessage());
    }

    @Test
    void createDoctor_ConvertsNameToLowercase() {
        DoctorRequest request = new DoctorRequest("LEA WONG");
        when(doctorRepository.existsByDoctorName("lea wong")).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(savedDoctor);

        DoctorResponse response = doctorService.createDoctor(request);

        assertEquals("lea wong", response.getDoctorName());
    }

    @Test
    void getAllDoctors_ReturnsListOfDoctors() {
        Doctor doctor2 = new Doctor("pamela upperson");
        doctor2.setId(2L);
        when(doctorRepository.findAll()).thenReturn(Arrays.asList(savedDoctor, doctor2));

        List<DoctorResponse> responses = doctorService.getAllDoctors();

        assertEquals(2, responses.size());
        assertEquals("lea wong", responses.get(0).getDoctorName());
        assertEquals("pamela upperson", responses.get(1).getDoctorName());
    }

    @Test
    void getAllDoctors_EmptyList_ReturnsEmptyList() {
        when(doctorRepository.findAll()).thenReturn(Collections.emptyList());

        List<DoctorResponse> responses = doctorService.getAllDoctors();

        assertTrue(responses.isEmpty());
    }

    @Test
    void getAvailableDates_DoctorExists_ReturnsFourDates() {
        when(doctorRepository.existsByDoctorName("lea wong")).thenReturn(true);
        when(appointmentRepository.findByDoctorAndDateBetween(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        List<AvailableDateResponse> availableDates = doctorService.getAvailableDates("lea wong");

        assertEquals(4, availableDates.size());
        for (AvailableDateResponse date : availableDates) {
            assertFalse(date.isBooked());
        }
    }

    @Test
    void getAvailableDates_DoctorNotExists_ThrowsException() {
        when(doctorRepository.existsByDoctorName("unknown")).thenReturn(false);

        assertThrows(DoctorService.DoctorNotFoundException.class,
                () -> doctorService.getAvailableDates("unknown"));
    }

    @Test
    void getAvailableDates_WithBookedAppointments_ShowsBookedStatus() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Appointment bookedAppointment = new Appointment("lea wong", "patient", tomorrow);

        when(doctorRepository.existsByDoctorName("lea wong")).thenReturn(true);
        when(appointmentRepository.findByDoctorAndDateBetween(eq("lea wong"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(bookedAppointment));

        List<AvailableDateResponse> availableDates = doctorService.getAvailableDates("lea wong");

        assertEquals(4, availableDates.size());
        assertTrue(availableDates.get(0).isBooked());
        assertFalse(availableDates.get(1).isBooked());
    }

    @Test
    void deleteDoctor_RegularDoctor_TransfersAppointmentsToDirector() {
        when(doctorRepository.findByDoctorName("lea wong")).thenReturn(Optional.of(savedDoctor));
        when(doctorRepository.existsByDoctorName("director")).thenReturn(true);

        DoctorResponse response = doctorService.deleteDoctor("lea wong");

        assertNotNull(response);
        assertEquals("lea wong", response.getDoctorName());
        verify(appointmentService).transferAppointmentsToDirector("lea wong");
        verify(doctorRepository).delete(savedDoctor);
    }

    @Test
    void deleteDoctor_RegularDoctor_CreatesDirectorIfNotExists() {
        when(doctorRepository.findByDoctorName("lea wong")).thenReturn(Optional.of(savedDoctor));
        when(doctorRepository.existsByDoctorName("director")).thenReturn(false);

        doctorService.deleteDoctor("lea wong");

        verify(doctorRepository).save(any(Doctor.class));
        verify(appointmentService).transferAppointmentsToDirector("lea wong");
    }

    @Test
    void deleteDoctor_Director_DeletesAllAppointments() {
        Doctor director = new Doctor("director");
        director.setId(99L);
        when(doctorRepository.findByDoctorName("director")).thenReturn(Optional.of(director));

        DoctorResponse response = doctorService.deleteDoctor("director");

        assertNotNull(response);
        assertEquals("director", response.getDoctorName());
        verify(appointmentService).deleteAppointmentsByDoctor("director");
        verify(appointmentService, never()).transferAppointmentsToDirector(anyString());
        verify(doctorRepository).delete(director);
    }

    @Test
    void deleteDoctor_DoctorNotExists_ThrowsException() {
        when(doctorRepository.findByDoctorName("unknown")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.deleteDoctor("unknown"));
        assertEquals("Doctor not found", exception.getMessage());
    }
}
