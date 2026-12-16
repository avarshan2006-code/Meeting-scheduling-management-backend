# Meeting Scheduling Management System (Backend)

## Problem
Teams and organizers need a reliable backend API to schedule, update, and manage meetings while preventing scheduling conflicts and securing user access. This Java 21 Spring Boot application validates incoming requests, enforces JWT and API key security, manages meeting and participant data in MongoDB, and provides interactive Swagger API documentation.

## Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0, Spring Security
- **Database:** MongoDB
- **Documentation:** Springdoc OpenAPI / Swagger UI
- **Build Tool:** Maven (`pom.xml`, `./mvnw`)
- **Containerization:** Docker (`Dockerfile`)

## Data Model
Data is stored in MongoDB (`spring.mongodb.uri`) with core collections for users and meetings.

Core meeting fields:
- `id`
- `title`
- `description`
- `startTime`
- `endTime`
- `organizerId`
- `participants`
- `status`

## Backend Workflow
1. Authenticate users via Spring Security and issue signed JWT tokens (`jwt.secret`, `jwt.expiration`).
2. Validate API keys (`X-API-KEY` / `Authorization: Bearer <token>`) and request payloads on protected routes.
3. Check scheduling rules and participant/time-slot availability in the service layer.
4. Persist and query meeting and user records in MongoDB.
5. Expose interactive API schemas and live endpoint testing via Swagger UI.

## Swagger & API Documentation
Interactive API documentation is available once the server is running:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (or `http://localhost:8080/swagger-ui/index.html`)
- **OpenAPI JSON Spec:** `http://localhost:8080/v3/api-docs`

To test protected endpoints in Swagger UI:
1. Call the login or register endpoint to obtain a JWT token (or copy your configured API key).
2. Click the **Authorize** button at the top right of Swagger UI.
3. Enter your credentials (`Bearer <your-token>` or API key) and execute requests.

## Configuration & Environment Variables
Application properties are configured in `src/main/resources/application.properties` using environment variables:
- `MONGODB_URI`: MongoDB connection string
- `JWT_SECRET`: Secret key used for signing JWT tokens
- `API_KEY`: API key for authenticating external/client requests *(if configured)*
- `PORT`: Server port (defaults to `8080`)

## Setup
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/avarshan2006-code/Meeting-scheduling-management-backend.git](https://github.com/avarshan2006-code/Meeting-scheduling-management-backend.git)
   cd Meeting-scheduling-management-backend