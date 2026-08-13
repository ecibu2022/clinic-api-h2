# Clinic Appointment API (H2)

Production-style Spring Boot 4.1 REST API for doctors, patients, and appointments. Persistence is **H2 in-memory**. No Docker required. Data resets when the app stops.

A doctor cannot have overlapping appointments. The second booking in a colliding window returns **HTTP 409**.

## Run

```powershell
cd "d:\Learning\Spring Boot\clinic-api-h2"
.\mvnw.cmd spring-boot:run
```

Or open `ClinicApiH2Application.java` and click **Run**.

API base URL: `http://localhost:8240`

- Swagger UI: http://localhost:8240/swagger-ui.html
- OpenAPI JSON: http://localhost:8240/v3/api-docs
- Health: http://localhost:8240/actuator/health
- H2 console: http://localhost:8240/h2-console (JDBC `jdbc:h2:mem:clinic`, user `sa`)

## Login

```powershell
curl -s -X POST http://localhost:8240/api/v1/auth/login `
  -H "Content-Type: application/json" `
  -d "{\"email\":\"receptionist@clinic.local\",\"password\":\"Clinic123!\"}"
```

Seeded users:

| Email | Password | Role |
| --- | --- | --- |
| `receptionist@clinic.local` | `Clinic123!` | `ROLE_STAFF` |
| `doctor@clinic.local` | `Doctor123!` | `ROLE_DOCTOR` |

Use the returned JWT as `Authorization: Bearer <token>` for all other `/api/v1/**` calls.

## Tests

```powershell
.\mvnw.cmd test
```
