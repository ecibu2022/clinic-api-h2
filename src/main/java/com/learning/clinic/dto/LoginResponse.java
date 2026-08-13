package com.learning.clinic.dto;

public record LoginResponse(
		String token,
		String tokenType,
		String email,
		String role,
		long expiresInMs
) {
}
