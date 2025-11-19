package com.hospital.booking.repository;

// Step 5: feat(repository): create AppointmentRepository

import com.hospital.booking.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor(String doctor);

    List<Appointment> findByDoctorAndDateBetween(String doctor, LocalDate startDate, LocalDate endDate);

    @Query("SELECT a.date, COUNT(a) FROM Appointment a GROUP BY a.date")
    List<Object[]> countAppointmentsByDate();

    @Query("SELECT a.doctor, COUNT(a) FROM Appointment a GROUP BY a.doctor")
    List<Object[]> countAppointmentsByDoctor();

    void deleteByDoctor(String doctor);
}
