# User Management Service

Spring Boot 3 based RBAC-enabled user management API with JWT authentication, Kafka event publishing, and MySQL persistence.

## Features
- User registration, login, and profile endpoints.
- BCrypt password hashing, JWT authentication, and method-level RBAC.
- Role management and admin-only statistics API.
- Kafka events for registrations and logins plus audit logging.
- MapStruct DTO mapping, Spring Validation, global exception handling.
- Swagger UI via Springdoc (`/swagger-ui.html`).
- Simple caching for `/api/users/me`.
- Dockerized stack (app + MySQL + Kafka + Zookeeper).

## Tech Stack
Spring Boot 3, Spring Security, Spring Data JPA, MySQL, Kafka, Spring Cache, MapStruct, Lombok, Springdoc, JJWT, Docker.

## Running the Project

### Option 1: Using Docker Compose (Recommended)

This is the easiest way to run the entire stack (application + MySQL + Kafka + Zookeeper).

**Prerequisites:**
- Docker and Docker Compose installed

**Steps:**
1. Navigate to the project root:
   ```bash
   cd /Users/home/Documents/VISITLY-assignment
   ```

2. Start all services:
   ```bash
   docker-compose up --build
   ```

3. Wait for services to start (about 30-60 seconds). You'll see:
   - MySQL starting on port 3306
   - Zookeeper starting on port 2181
   - Kafka starting on ports 9092-9093
   - Spring Boot application starting on port 8080

4. Verify the application is running:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

5. Access Swagger UI:
   - Open your browser: `http://localhost:8080/swagger-ui.html`

**Services:**
- **Application**: `http://localhost:8080`
- **MySQL**: `localhost:3306` (user: `visitly`, password: `visitly`, database: `users_db`)
- **Kafka**: `localhost:9092`
- **Zookeeper**: `localhost:2181`

**Default Admin Credentials:**
- Email: `admin@visitly.com`
- Password: `ChangeMe123!`

**To stop all services:**
```bash
docker-compose down
```

**To stop and remove volumes (clean database):**
```bash
docker-compose down -v
```

### Option 2: Running Locally (Without Docker)

**Prerequisites:**
- JDK 17 or higher
- Maven 3.9+ (or use the included `./mvnw` wrapper)
- MySQL 8.0+ running locally
- Kafka and Zookeeper running locally

**Steps:**
1. Start MySQL and create the database:
   ```sql
   CREATE DATABASE users_db;
   ```

2. Start Kafka and Zookeeper (if not already running)

3. Navigate to the user-service directory:
   ```bash
   cd user-service
   ```

4. Configure environment variables (optional, defaults in `application.yml`):
   ```bash
   export APP_DB_URL=jdbc:mysql://localhost:3306/users_db?createDatabaseIfNotExist=true&useSSL=false
   export APP_DB_USERNAME=root
   export APP_DB_PASSWORD=your_password
   export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
   export JWT_SECRET=ThisIsA256BitKeyForJwtSigning123!
   export JWT_EXPIRATION_MINUTES=120
   ```

5. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

   Or if you have Maven installed:
   ```bash
   mvn spring-boot:run
   ```

6. The application will start on `http://localhost:8080`

### Testing the Endpoints

A test script is provided to verify all endpoints:

```bash
./test-endpoints.sh
```

This script will:
1. Register a new user
2. Login and get JWT token
3. Fetch user profile
4. Test admin endpoints (role creation, role assignment, stats)
5. Verify security (unauthorized access returns 403)

## API Overview
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/register` | Register user |
| POST | `/api/users/login` | Login, returns JWT |
| GET | `/api/users/me` | Current user profile (cached) |
| POST | `/api/roles` | Create role (ADMIN only) |
| POST | `/api/users/{id}/roles` | Assign roles (ADMIN only) |
| GET | `/api/admin/stats` | Admin statistics |

Events:
- `user.registration.events` topic - Published on user registration
- `user.login.events` topic - Published on user login

## Testing

### Running Unit and Integration Tests

```bash
cd user-service
./mvnw test
```

Includes MockMvc integration test covering the full secured flow (registration → login → profile retrieval).

### Manual API Testing

You can use the provided test script:
```bash
./test-endpoints.sh
```

Or use curl/Postman/Swagger UI:

1. **Register a user:**
   ```bash
   curl -X POST http://localhost:8080/api/users/register \
     -H "Content-Type: application/json" \
     -d '{"username":"testuser","email":"test@example.com","password":"Password123!"}'
   ```

2. **Login:**
   ```bash
   curl -X POST http://localhost:8080/api/users/login \
     -H "Content-Type: application/json" \
     -d '{"email":"test@example.com","password":"Password123!"}'
   ```
   Copy the `token` from the response.

3. **Get current user profile:**
   ```bash
   curl -X GET http://localhost:8080/api/users/me \
     -H "Authorization: Bearer YOUR_TOKEN_HERE"
   ```

4. **Admin endpoints** (use admin token):
   - Create role: `POST /api/roles`
   - Assign roles: `POST /api/users/{userId}/roles`
   - Get stats: `GET /api/admin/stats`

**Swagger UI:** Visit `http://localhost:8080/swagger-ui.html` for interactive API documentation.

## Design Notes
- Layered architecture (Controller → Service → Repository).
- JWT filter ensures stateless auth; `@PreAuthorize` secures admin endpoints.
- Global `@ControllerAdvice` centralizes error responses.
- Caching via `ConcurrentMapCacheManager` for profile endpoint.
- Audit logs stored in `audit_logs` table for key actions.

## Next Steps
- Add consumer for Kafka events.
- Extend integration tests for role endpoints.
- Add Flyway or Liquibase migrations.

