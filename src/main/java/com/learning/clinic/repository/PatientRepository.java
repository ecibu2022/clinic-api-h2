package com.learning.clinic.repository;

import com.learning.clinic.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

	boolean existsByEmail(String email);
}
