# Public Transport Route Optimization System Backend

## Student Information

- **Student Name:** BAHATI ARSENE
- **Student ID:** 27189
- **Project Name:** Public Transport Route Optimization System

## Project Description

This project is a Spring Boot REST API for managing public transportation operations. It uses PostgreSQL and Spring Data JPA to manage passengers, drivers, buses, routes, trips, and fare receipts.

The backend includes entity relationships, CRUD operations, and additional business logic and query methods for the project requirements.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA and Hibernate
- PostgreSQL
- Maven
- Postman

## Prerequisites

Before running the application, install:

1. A JDK version compatible with the project's `pom.xml`.
2. PostgreSQL and pgAdmin 4.
3. Git.
4. Postman for API testing.

## Database Configuration

1. Open pgAdmin 4.
2. Create a database named `public_transport`, if it does not already exist.
3. Configure your PostgreSQL connection in `src/main/resources/application.properties`, or set the following environment variables in PowerShell:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/public_transport"
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "YOUR_REAL_POSTGRES_PASSWORD"
   ```

Replace the password placeholder with your actual local PostgreSQL password. Never commit real passwords or other secrets to GitHub.

## How to Run the API

1. Clone this repository:

   ```powershell
   git clone https://github.com/YOUR_GITHUB_USERNAME/public-transport-route-optimization-system-backend.git
   ```

2. Enter the project directory:

   ```powershell
   cd public-transport-route-optimization-system-backend
   ```

3. Ensure PostgreSQL is running and the database has been created.

4. Configure the database credentials.

5. Start the application on Windows:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

6. Wait for Spring Boot to finish starting. The API uses port `8080`.

## Testing the API

Base URL:

`http://localhost:8080`

Example endpoints:

- `GET /api/status`
- `GET /api/routes/all`
- `GET /api/trips/page?page=0&size=5&sort=tripDate,desc`
- `GET /api/trips/stats/by-status`

Use Postman to test the endpoints and inspect successful and error responses.

## Postman Collection

Import the following collection into Postman:

`public-transport-route-optimization-system-midterm.postman_collection.json`

The collection should contain one request for each requirement, named using its requirement ID, such as A2, B1, C4, or D2.

## GitHub Repository

Repository: https://github.com/bahati001/public-transport-route-optimization-system-backend



