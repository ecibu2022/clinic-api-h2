package com.learning.clinic.service;

import com.learning.clinic.dto.DoctorRequest;
import com.learning.clinic.dto.DoctorResponse;
import com.learning.clinic.entity.Doctor;
import com.learning.clinic.exception.DuplicateResourceException;
import com.learning.clinic.exception.ResourceNotFoundException;
import com.learning.clinic.repository.DoctorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DoctorService {

	private final DoctorRepository doctorRepository;

	public DoctorService(DoctorRepository doctorRepository) {
		this.doctorRepository = doctorRepository;
	}

	public DoctorResponse create(DoctorRequest request) {
		if (doctorRepository.existsByEmail(request.email())) {
			throw new DuplicateResourceException("Doctor email already exists: " + request.email());
		}
		Doctor doctor = new Doctor(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.specialty());
		return DoctorResponse.from(doctorRepository.save(doctor));
	}

	@Transactional(readOnly = true)
	public List<DoctorResponse> findAll() {
		return doctorRepository.findAll().stream()
				.map(DoctorResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public DoctorResponse findById(Long id) {
		return DoctorResponse.from(getDoctor(id));
	}

	@Transactional(readOnly = true)
	public Doctor getDoctor(Long id) {
		return doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
	}
}
