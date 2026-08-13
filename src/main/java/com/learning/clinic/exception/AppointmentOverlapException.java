package com.learning.clinic.exception;

public class AppointmentOverlapException extends RuntimeException {

	public AppointmentOverlapException(String message) {
		super(message);
	}
}
