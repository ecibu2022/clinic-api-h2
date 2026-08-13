package com.learning.clinic;

import com.learning.clinic.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class ClinicApiH2Application {

	public static void main(String[] args) {
		SpringApplication.run(ClinicApiH2Application.class, args);
	}

}
