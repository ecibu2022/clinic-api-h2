package com.learning.clinic.dto;

import com.learning.clinic.entity.Doctor;
import java.time.Instant;

public record DoctorResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		String specialty,
		Instant createdAt
) {

	public static DoctorResponse from(Doctor doctor) {
		return new DoctorResponse(
				doctor.getId(),
				doctor.getFirstName(),
				doctor.getLastName(),
				doctor.getEmail(),
				doctor.getSpecialty(),
				doctor.getCreatedAt()
		);
	}
}
