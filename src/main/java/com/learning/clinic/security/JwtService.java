package com.learning.clinic.security;

import com.learning.clinic.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final JwtProperties jwtProperties;

	public JwtService(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
	}

	public String generateToken(UserDetails user) {
		Instant now = Instant.now();
		Instant expiration = now.plusMillis(jwtProperties.expirationMs());
		String role = user.getAuthorities().stream()
				.findFirst()
				.map(GrantedAuthority::getAuthority)
				.orElse("ROLE_STAFF");

		return Jwts.builder()
				.subject(user.getUsername())
				.claim("role", role)
				.issuedAt(Date.from(now))
				.expiration(Date.from(expiration))
				.signWith(signingKey())
				.compact();
	}

	public String extractEmail(String token) {
		return parse(token).getSubject();
	}

	public boolean isValid(String token, UserDetails user) {
		Claims claims = parse(token);
		return user.getUsername().equals(claims.getSubject())
				&& claims.getExpiration().toInstant().isAfter(Instant.now());
	}

	private Claims parse(String token) {
		return Jwts.parser()
				.verifyWith(signingKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	private SecretKey signingKey() {
		return Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
	}
}
