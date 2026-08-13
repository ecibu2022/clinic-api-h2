package com.learning.clinic.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI clinicApiOpenAPI() {
		SecurityScheme bearer = new SecurityScheme()
				.type(SecurityScheme.Type.HTTP)
				.scheme("bearer")
				.bearerFormat("JWT");

		return new OpenAPI()
				.components(new Components().addSecuritySchemes("bearer-jwt", bearer))
				.addSecurityItem(new SecurityRequirement().addList("bearer-jwt"))
				.info(new Info()
						.title("Clinic Appointment API")
						.description("""
								REST API for clinic doctors, patients, and appointments.

								A doctor cannot have overlapping appointments (HTTP 409).
								Authenticate with POST /api/v1/auth/login, then use the JWT bearer token.
								""")
						.version("1.0.0")
						.contact(new Contact()
								.name("Spring Boot Learning")
								.email("clinic@example.com")));
	}
}
