package com.learning.clinic.dto;

import com.learning.clinic.entity.Patient;
import java.time.Instant;

public record PatientResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		String phone,
		Instant createdAt
) {

	public static PatientResponse from(Patient patient) {
		return new PatientResponse(
				patient.getId(),
				patient.getFirstName(),
				patient.getLastName(),
				patient.getEmail(),
				patient.getPhone(),
				patient.getCreatedAt()
		);
	}
}
