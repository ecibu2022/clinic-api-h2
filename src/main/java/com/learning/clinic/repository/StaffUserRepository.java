package com.learning.clinic.repository;

import com.learning.clinic.entity.StaffUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffUserRepository extends JpaRepository<StaffUser, Long> {

	Optional<StaffUser> findByEmail(String email);

	boolean existsByEmail(String email);
}
