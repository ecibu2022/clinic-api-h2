package com.learning.clinic.config;

import com.learning.clinic.entity.Doctor;
import com.learning.clinic.entity.Patient;
import com.learning.clinic.entity.StaffUser;
import com.learning.clinic.repository.DoctorRepository;
import com.learning.clinic.repository.PatientRepository;
import com.learning.clinic.repository.StaffUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

	private final StaffUserRepository staffUserRepository;
	private final DoctorRepository doctorRepository;
	private final PatientRepository patientRepository;
	private final PasswordEncoder passwordEncoder;

	public DataSeeder(
			StaffUserRepository staffUserRepository,
			DoctorRepository doctorRepository,
			PatientRepository patientRepository,
			PasswordEncoder passwordEncoder) {
		this.staffUserRepository = staffUserRepository;
		this.doctorRepository = doctorRepository;
		this.patientRepository = patientRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		seedStaff();
		seedDoctors();
		seedPatients();
	}

	private void seedStaff() {
		if (staffUserRepository.count() > 0) {
			return;
		}
		staffUserRepository.save(new StaffUser(
				"receptionist@clinic.local",
				passwordEncoder.encode("Clinic123!"),
				"ROLE_STAFF"));
		staffUserRepository.save(new StaffUser(
				"doctor@clinic.local",
				passwordEncoder.encode("Doctor123!"),
				"ROLE_DOCTOR"));
	}

	private void seedDoctors() {
		if (doctorRepository.count() > 0) {
			return;
		}
		doctorRepository.save(new Doctor("Jane", "Smith", "jane.smith@clinic.local", "Cardiology"));
		doctorRepository.save(new Doctor("John", "Doe", "john.doe@clinic.local", "General Practice"));
	}

	private void seedPatients() {
		if (patientRepository.count() > 0) {
			return;
		}
		patientRepository.save(new Patient("Alice", "Nguyen", "alice@example.com", "555-0101"));
		patientRepository.save(new Patient("Bob", "Garcia", "bob@example.com", "555-0102"));
	}
}
