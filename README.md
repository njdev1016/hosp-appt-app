# Hospital Appointment Booking System

A REST API for managing hospital appointments, doctors, and statistics built with Spring Boot.

## Features

### Stage 1 - Appointment Management
- **POST /setAppointment** - Create appointments with automatic name normalization (lowercase)
- **DELETE /deleteAppointment?id={N}** - Delete appointments by ID
- **GET /appointments** - Retrieve all appointments

### Stage 2 - Doctor Management
- **POST /newDoctor** - Register new doctors
- **GET /allDoctorslist** - List all registered doctors
- **GET /availableDatesByDoctor?doc={name}** - Get 4-day availability for a doctor

### Stage 3 - Doctor Deletion with Transfer Logic
- **DELETE /deleteDoctor?doc={name}** - Delete doctor and transfer appointments to "director"
- Automatic "director" creation when needed
- Special handling for "director" deletion (removes all associated appointments)

### Stage 4 - Statistics
- **GET /statisticsDay** - Appointment count per day
- **GET /statisticsDoc** - Appointment count per doctor

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (runtime)
- PostgreSQL (integration tests)
- Testcontainers
- JUnit 5
- Maven

## Prerequisites

- Java 17+
- Maven 3.6+
- Docker (for running tests and containerized deployment)

## Build and Run

### Local Development

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Running Tests

```bash
# Run all tests (requires Docker for Testcontainers)
mvn test

# Run only unit tests
mvn test -Dtest="*Test"

# Run only integration tests
mvn test -Dtest="*IT"
```

### Docker Deployment

#### Build Docker Image

Create a `Dockerfile` in the project root:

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

#### Build and Run with Docker

```bash
# Build the image
docker build -t hospital-booking:latest .

# Run with H2 (in-memory)
docker run -p 8080:8080 hospital-booking:latest

# Run with PostgreSQL
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/hospital \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect \
  hospital-booking:latest
```

#### Docker Compose

Create a `docker-compose.yml`:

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

Run with:

```bash
docker-compose up -d
```

## API Examples

### Create an Appointment

```bash
curl -X POST http://localhost:8080/setAppointment \
  -H "Content-Type: application/json" \
  -d '{"doctor": "Dr. House", "patient": "John Doe", "date": "2024-01-15"}'
```

### Create a Doctor

```bash
curl -X POST http://localhost:8080/newDoctor \
  -H "Content-Type: application/json" \
  -d '{"doctorName": "Lea Wong"}'
```

### Get Available Dates

```bash
curl http://localhost:8080/availableDatesByDoctor?doc=lea%20wong
```

### Get Statistics

```bash
curl http://localhost:8080/statisticsDay
curl http://localhost:8080/statisticsDoc
```

## Future Enhancements

### Authentication & Authorization
- JWT-based authentication
- Role-based access control (Admin, Doctor, Patient, Receptionist)
- OAuth2 integration for third-party login

### Patient Management
- Patient registration and profiles
- Medical history tracking
- Patient search and filtering

### Advanced Scheduling
- Time slots (not just dates) for appointments
- Recurring appointments
- Appointment reminders via email/SMS
- Waitlist management
- Automatic rescheduling suggestions

### Doctor Features
- Doctor specializations and departments
- Doctor schedules and working hours
- Vacation/leave management
- Doctor ratings and reviews

### Notifications
- Email notifications for appointment confirmations
- SMS reminders before appointments
- Push notifications for mobile apps

### Reporting & Analytics
- Dashboard with visual charts
- Export reports to PDF/Excel
- Appointment trends analysis
- Revenue tracking

### Integration
- Calendar sync (Google Calendar, Outlook)
- Payment gateway integration
- Insurance verification
- Electronic Health Records (EHR) integration

### Technical Improvements
- API versioning
- Rate limiting
- Caching with Redis
- Full-text search with Elasticsearch
- Audit logging
- API documentation with OpenAPI/Swagger
- GraphQL endpoint
- WebSocket for real-time updates

### Mobile & Frontend
- REST API for mobile apps
- Admin dashboard UI
- Patient portal
- Doctor mobile app

## H2 Console

Access the H2 database console at `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:file:./data/hospital`
- Username: `sa`
- Password: (empty)

## License

MIT License
