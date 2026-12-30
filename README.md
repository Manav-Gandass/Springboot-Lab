# Home Repair Service Hub

Spring Boot REST API for managing customer profiles and home repair requests.

## Tech Stack
- Java 17
- Spring Boot (Web MVC, Data JPA, Bean Validation)
- PostgreSQL

## Setup

1. Create a PostgreSQL database named `homerepairhub`.
2. Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and add your local database credentials (or set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`).
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Run tests:
   ```bash
   ./mvnw test
   ```
