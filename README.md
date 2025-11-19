# Hospital Appointment Booking System

REST API for managing hospital appointments, doctors, and statistics built with Spring Boot.

## Endpoints

- POST /setAppointment - create appointment (names converted to lowercase)
- DELETE /deleteAppointment?id={N} - delete appointment by ID
- GET /appointments - get all appointments
- POST /newDoctor - register new doctor
- GET /allDoctorslist - list all doctors
- GET /availableDatesByDoctor?doc={name} - get 4-day availability
- DELETE /deleteDoctor?doc={name} - delete doctor (transfers appointments to "director")
- GET /statisticsDay - appointment count per day
- GET /statisticsDoc - appointment count per doctor

## Tech Stack

- Java 17, Spring Boot 3.2.0, Spring Data JPA
- H2 Database (runtime), PostgreSQL (tests)
- Testcontainers, JUnit 5, Maven

## Build and Run

```bash
# build
mvn clean install

# run
mvn spring-boot:run

# test (requires Docker)
mvn test
```

## Docker

```dockerfile
FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# build and run
docker build -t hospital-booking:latest .
docker run -p 8080:8080 hospital-booking:latest
```

### Docker Compose

```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/hospital
      - SPRING_DATASOURCE_USERNAME=postgres
      - SPRING_DATASOURCE_PASSWORD=postgres
      - SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect
      - SPRING_JPA_HIBERNATE_DDL_AUTO=update
    depends_on:
      - db
  db:
    image: postgres:15-alpine
    ports:
      - "5432:5432"
    environment:
      - POSTGRES_DB=hospital
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=postgres
    volumes:
      - postgres_data:/var/lib/postgresql/data
volumes:
  postgres_data:
```

```bash
docker-compose up -d
```

## Future Enhancements

- JWT authentication and role-based access control (Admin, Doctor, Patient)
- patient registration, profiles, and medical history
- time slots instead of just dates, recurring appointments
- doctor specializations, schedules, working hours, vacation management
- email/SMS notifications and appointment reminders
- dashboard with charts, PDF/Excel reports, analytics
- calendar sync (Google, Outlook), payment gateway, insurance verification
- API versioning, rate limiting, Redis caching, Elasticsearch
- OpenAPI/Swagger documentation, GraphQL endpoint
- admin dashboard UI, patient portal, mobile apps
