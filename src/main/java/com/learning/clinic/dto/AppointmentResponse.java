package com.learning.clinic.dto;

import com.learning.clinic.entity.Appointment;
import java.time.Instant;

public record AppointmentResponse(
		Long id,
		Long doctorId,
		Long patientId,
		String doctorName,
		String patientName,
		Instant startAt,
		Instant endAt,
		String reason,
		String status,
		Instant createdAt
) {

	public static AppointmentResponse from(Appointment appointment) {
		return new AppointmentResponse(
				appointment.getId(),
				appointment.getDoctor().getId(),
				appointment.getPatient().getId(),
				appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName(),
				appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName(),
				appointment.getStartAt(),
				appointment.getEndAt(),
				appointment.getReason(),
				appointment.getStatus().name(),
				appointment.getCreatedAt()
		);
	}
}
