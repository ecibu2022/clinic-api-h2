package com.learning.clinic.repository;

import com.learning.clinic.entity.Appointment;
import com.learning.clinic.entity.AppointmentStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	@Query("""
			SELECT a FROM Appointment a
			JOIN FETCH a.doctor
			JOIN FETCH a.patient
			WHERE a.id = :id
			""")
	Optional<Appointment> findByIdWithRelations(@Param("id") Long id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT a FROM Appointment a
			WHERE a.doctor.id = :doctorId
			  AND a.status <> :cancelled
			  AND a.startAt < :endAt
			  AND a.endAt > :startAt
			""")
	List<Appointment> findOverlappingForUpdate(
			@Param("doctorId") Long doctorId,
			@Param("startAt") Instant startAt,
			@Param("endAt") Instant endAt,
			@Param("cancelled") AppointmentStatus cancelled);

	@Query("""
			SELECT a FROM Appointment a
			JOIN FETCH a.doctor
			JOIN FETCH a.patient
			WHERE a.doctor.id = :doctorId
			  AND (:from IS NULL OR a.endAt > :from)
			  AND (:to IS NULL OR a.startAt < :to)
			ORDER BY a.startAt
			""")
	List<Appointment> findByDoctorAndRange(
			@Param("doctorId") Long doctorId,
			@Param("from") Instant from,
			@Param("to") Instant to);
}
