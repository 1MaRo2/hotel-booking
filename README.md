# Hotel Booking System

A Spring Boot RESTful API for hotel booking management with JWT authentication.

## Tech Stack
- Java 17+
- Spring Boot
- Spring Security (JWT)
- Maven
- JPA/Hibernate

## Features
- User registration and login with JWT tokens
- Hotel and room management
- Booking creation and tracking
- Role-based access control

## Getting Started

### Prerequisites
- Java JDK 17 or higher
- Maven 3.6+

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Application runs on `http://localhost:8080` by default.

## API Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login and get JWT | Public |
| GET | `/api/hotels` | List all hotels | Public |
| POST | `/api/hotels` | Create hotel | Admin |
| POST | `/api/bookings` | Create booking | User |

## Configuration
Edit `src/main/resources/application.properties` for database and JWT settings.
