package com.learning.clinic.service;

import com.learning.clinic.dto.PatientRequest;
import com.learning.clinic.dto.PatientResponse;
import com.learning.clinic.entity.Patient;
import com.learning.clinic.exception.DuplicateResourceException;
import com.learning.clinic.exception.ResourceNotFoundException;
import com.learning.clinic.repository.PatientRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientService {

	private final PatientRepository patientRepository;

	public PatientService(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	public PatientResponse create(PatientRequest request) {
		if (patientRepository.existsByEmail(request.email())) {
			throw new DuplicateResourceException("Patient email already exists: " + request.email());
		}
		Patient patient = new Patient(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.phone());
		return PatientResponse.from(patientRepository.save(patient));
	}

	@Transactional(readOnly = true)
	public List<PatientResponse> findAll() {
		return patientRepository.findAll().stream()
				.map(PatientResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public PatientResponse findById(Long id) {
		return PatientResponse.from(getPatient(id));
	}

	@Transactional(readOnly = true)
	public Patient getPatient(Long id) {
		return patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
	}
}
