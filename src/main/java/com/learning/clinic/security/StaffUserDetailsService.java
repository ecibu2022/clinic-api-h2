package com.learning.clinic.security;

import com.learning.clinic.repository.StaffUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StaffUserDetailsService implements UserDetailsService {

	private final StaffUserRepository staffUserRepository;

	public StaffUserDetailsService(StaffUserRepository staffUserRepository) {
		this.staffUserRepository = staffUserRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return staffUserRepository.findByEmail(email)
				.map(user -> User.withUsername(user.getEmail())
						.password(user.getPasswordHash())
						.authorities(user.getRole())
						.build())
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
	}
}
