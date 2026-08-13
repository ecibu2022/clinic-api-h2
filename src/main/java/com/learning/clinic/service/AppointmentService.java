package com.learning.clinic.service;

import com.learning.clinic.dto.AppointmentRequest;
import com.learning.clinic.dto.AppointmentResponse;
import com.learning.clinic.entity.Appointment;
import com.learning.clinic.entity.AppointmentStatus;
import com.learning.clinic.entity.Doctor;
import com.learning.clinic.entity.Patient;
import com.learning.clinic.exception.AppointmentOverlapException;
import com.learning.clinic.exception.ResourceNotFoundException;
import com.learning.clinic.repository.AppointmentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppointmentService {

	private final AppointmentRepository appointmentRepository;
	private final DoctorService doctorService;
	private final PatientService patientService;

	public AppointmentService(
			AppointmentRepository appointmentRepository,
			DoctorService doctorService,
			PatientService patientService) {
		this.appointmentRepository = appointmentRepository;
		this.doctorService = doctorService;
		this.patientService = patientService;
	}

	public AppointmentResponse create(AppointmentRequest request) {
		if (!request.endAt().isAfter(request.startAt())) {
			throw new IllegalArgumentException("endAt must be after startAt");
		}

		Doctor doctor = doctorService.getDoctor(request.doctorId());
		Patient patient = patientService.getPatient(request.patientId());

		List<Appointment> overlaps = appointmentRepository.findOverlappingForUpdate(
				doctor.getId(),
				request.startAt(),
				request.endAt(),
				AppointmentStatus.CANCELLED);
		if (!overlaps.isEmpty()) {
			throw new AppointmentOverlapException(
					"Doctor already has an appointment that overlaps this time range");
		}

		Appointment appointment = new Appointment();
		appointment.setDoctor(doctor);
		appointment.setPatient(patient);
		appointment.setStartAt(request.startAt());
		appointment.setEndAt(request.endAt());
		appointment.setReason(request.reason());
		appointment.setStatus(AppointmentStatus.SCHEDULED);

		Appointment saved = appointmentRepository.save(appointment);
		return AppointmentResponse.from(saved);
	}

	@Transactional(readOnly = true)
	public AppointmentResponse findById(Long id) {
		return AppointmentResponse.from(getAppointment(id));
	}

	@Transactional(readOnly = true)
	public List<AppointmentResponse> findByDoctorAndRange(Long doctorId, Instant from, Instant to) {
		doctorService.getDoctor(doctorId);
		return appointmentRepository.findByDoctorAndRange(doctorId, from, to).stream()
				.map(AppointmentResponse::from)
				.toList();
	}

	public AppointmentResponse cancel(Long id) {
		Appointment appointment = getAppointment(id);
		appointment.setStatus(AppointmentStatus.CANCELLED);
		return AppointmentResponse.from(appointment);
	}

	private Appointment getAppointment(Long id) {
		return appointmentRepository.findByIdWithRelations(id)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
	}
}
