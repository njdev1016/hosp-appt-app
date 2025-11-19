package com.hospital.booking.repository;

// Step 21: feat(repository): create DoctorRepository

import com.hospital.booking.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByDoctorName(String doctorName);

    boolean existsByDoctorName(String doctorName);
}
