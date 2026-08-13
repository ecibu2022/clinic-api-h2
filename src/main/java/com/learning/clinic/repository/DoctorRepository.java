package com.learning.clinic.repository;

import com.learning.clinic.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	boolean existsByEmail(String email);
}
