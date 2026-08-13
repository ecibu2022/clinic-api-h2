package com.learning.clinic.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record AppointmentRequest(
		@NotNull(message = "doctorId is required")
		Long doctorId,

		@NotNull(message = "patientId is required")
		Long patientId,

		@NotNull(message = "startAt is required")
		Instant startAt,

		@NotNull(message = "endAt is required")
		Instant endAt,

		@Size(max = 500)
		String reason
) {
}
