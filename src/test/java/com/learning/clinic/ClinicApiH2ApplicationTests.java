package com.learning.clinic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ClinicApiH2ApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void loginReturns200() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "receptionist@clinic.local",
								  "password": "Clinic123!"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"));
	}

	@Test
	void overlappingAppointmentsReturn409() throws Exception {
		String token = loginToken();
		long doctorId = createDoctor(token, "Overlap", "Doc");
		long patientId = createPatient(token, "Overlap", "Pat");

		String first = """
				{
				  "doctorId": %d,
				  "patientId": %d,
				  "startAt": "2030-03-01T10:00:00Z",
				  "endAt": "2030-03-01T11:00:00Z",
				  "reason": "Checkup"
				}
				""".formatted(doctorId, patientId);

		mockMvc.perform(post("/api/v1/appointments")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(first))
				.andExpect(status().isCreated());

		String overlapping = """
				{
				  "doctorId": %d,
				  "patientId": %d,
				  "startAt": "2030-03-01T10:30:00Z",
				  "endAt": "2030-03-01T11:30:00Z",
				  "reason": "Follow-up"
				}
				""".formatted(doctorId, patientId);

		mockMvc.perform(post("/api/v1/appointments")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(overlapping))
				.andExpect(status().isConflict());
	}

	@Test
	void nonOverlappingAppointmentsReturn201() throws Exception {
		String token = loginToken();
		long doctorId = createDoctor(token, "Free", "Doc");
		long patientId = createPatient(token, "Free", "Pat");

		String first = """
				{
				  "doctorId": %d,
				  "patientId": %d,
				  "startAt": "2030-04-01T10:00:00Z",
				  "endAt": "2030-04-01T11:00:00Z",
				  "reason": "Consult"
				}
				""".formatted(doctorId, patientId);

		mockMvc.perform(post("/api/v1/appointments")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(first))
				.andExpect(status().isCreated());

		String next = """
				{
				  "doctorId": %d,
				  "patientId": %d,
				  "startAt": "2030-04-01T11:00:00Z",
				  "endAt": "2030-04-01T12:00:00Z",
				  "reason": "Labs"
				}
				""".formatted(doctorId, patientId);

		mockMvc.perform(post("/api/v1/appointments")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(next))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.status").value("SCHEDULED"));
	}

	private String loginToken() throws Exception {
		String body = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "receptionist@clinic.local",
								  "password": "Clinic123!"
								}
								"""))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return JsonPath.read(body, "$.token");
	}

	private long createDoctor(String token, String firstName, String lastName) throws Exception {
		String email = firstName.toLowerCase() + "." + UUID.randomUUID() + "@clinic.local";
		String body = mockMvc.perform(post("/api/v1/doctors")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "%s",
								  "lastName": "%s",
								  "email": "%s",
								  "specialty": "General Practice"
								}
								""".formatted(firstName, lastName, email)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return idFrom(body);
	}

	private long createPatient(String token, String firstName, String lastName) throws Exception {
		String email = firstName.toLowerCase() + "." + UUID.randomUUID() + "@example.com";
		String body = mockMvc.perform(post("/api/v1/patients")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "%s",
								  "lastName": "%s",
								  "email": "%s",
								  "phone": "555-0199"
								}
								""".formatted(firstName, lastName, email)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return idFrom(body);
	}

	private long idFrom(String json) {
		Number id = JsonPath.read(json, "$.id");
		return id.longValue();
	}
}
