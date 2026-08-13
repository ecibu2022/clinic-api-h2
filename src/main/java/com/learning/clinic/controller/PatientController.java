package com.learning.clinic.controller;

import com.learning.clinic.dto.PatientRequest;
import com.learning.clinic.dto.PatientResponse;
import com.learning.clinic.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/patients")
@Tag(name = "Patients")
public class PatientController {

	private final PatientService patientService;

	public PatientController(PatientService patientService) {
		this.patientService = patientService;
	}

	@PostMapping
	@Operation(summary = "Create a patient")
	@ApiResponse(responseCode = "201", description = "Created")
	@ApiResponse(responseCode = "409", description = "Email already exists")
	public ResponseEntity<PatientResponse> create(@Valid @RequestBody PatientRequest request) {
		PatientResponse created = patientService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping
	@Operation(summary = "List patients")
	public List<PatientResponse> findAll() {
		return patientService.findAll();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get patient by id")
	@ApiResponse(responseCode = "404", description = "Not found")
	public PatientResponse findById(@PathVariable Long id) {
		return patientService.findById(id);
	}
}
