package com.learning.clinic.service;

import com.learning.clinic.config.JwtProperties;
import com.learning.clinic.dto.LoginRequest;
import com.learning.clinic.dto.LoginResponse;
import com.learning.clinic.exception.InvalidCredentialsException;
import com.learning.clinic.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final JwtProperties jwtProperties;

	public AuthService(
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			JwtProperties jwtProperties) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.jwtProperties = jwtProperties;
	}

	public LoginResponse login(LoginRequest request) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.email(), request.password()));
			UserDetails user = (UserDetails) authentication.getPrincipal();
			String token = jwtService.generateToken(user);
			String role = user.getAuthorities().stream()
					.findFirst()
					.map(GrantedAuthority::getAuthority)
					.orElse("ROLE_STAFF");
			return new LoginResponse(token, "Bearer", user.getUsername(), role, jwtProperties.expirationMs());
		} catch (BadCredentialsException ex) {
			throw new InvalidCredentialsException("Invalid email or password");
		}
	}
}
