package com.learning.clinic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoctorRequest(
		@NotBlank(message = "firstName is required")
		@Size(max = 100)
		String firstName,

		@NotBlank(message = "lastName is required")
		@Size(max = 100)
		String lastName,

		@NotBlank(message = "email is required")
		@Email(message = "email must be a valid address")
		String email,

		@NotBlank(message = "specialty is required")
		@Size(max = 120)
		String specialty
) {
}
