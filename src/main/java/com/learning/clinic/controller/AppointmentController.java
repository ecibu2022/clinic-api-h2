package com.learning.clinic.controller;

import com.learning.clinic.dto.AppointmentRequest;
import com.learning.clinic.dto.AppointmentResponse;
import com.learning.clinic.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/appointments")
@Tag(name = "Appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;

	public AppointmentController(AppointmentService appointmentService) {
		this.appointmentService = appointmentService;
	}

	@PostMapping
	@Operation(summary = "Book an appointment", description = "Returns 409 if the doctor already has an overlapping appointment.")
	@ApiResponse(responseCode = "201", description = "Created")
	@ApiResponse(responseCode = "409", description = "Overlapping appointment")
	public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
		AppointmentResponse created = appointmentService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get appointment by id")
	@ApiResponse(responseCode = "404", description = "Not found")
	public AppointmentResponse findById(@PathVariable Long id) {
		return appointmentService.findById(id);
	}

	@GetMapping
	@Operation(summary = "List appointments for a doctor", description = "Optional from/to filter overlapping the given window.")
	public List<AppointmentResponse> findByDoctorAndRange(
			@RequestParam Long doctorId,
			@RequestParam(required = false) Instant from,
			@RequestParam(required = false) Instant to) {
		return appointmentService.findByDoctorAndRange(doctorId, from, to);
	}

	@PostMapping("/{id}/cancel")
	@Operation(summary = "Cancel an appointment")
	@ApiResponse(responseCode = "200", description = "Cancelled")
	@ApiResponse(responseCode = "404", description = "Not found")
	public AppointmentResponse cancel(@PathVariable Long id) {
		return appointmentService.cancel(id);
	}
}
