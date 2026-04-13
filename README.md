# TaskFlow (Backend-Only Submission)

TaskFlow is a robust task management system built natively using **Spring Boot 3** and **Java 21**, with a **PostgreSQL** database. This submission satisfies the Backend-Only track of the TaskFlow evaluation.

## 1. Architecture Decisions

- **Java 21 & Spring Boot**: Selected for robust typing, vast ecosystem, and standard REST support.
- **Spring Data JPA & Flyway**: JPA is used purely for data access, while **Hibernate `ddl-auto` is completely disabled**. Flyway is exclusively responsible for database schemas, guaranteeing deterministic migrations and schema stability across environments.
- **Stateless JWT Auth**: Decoupled, stateless sessions ensuring horizontal scalability. A bespoke `@RestControllerAdvice` guarantees exact matching with the required JSON error shapes (e.g. `400` validation constraints mapping specific fields).
- **Docker Multi-Stage**: Ensures that the final Docker container contains only the JRE and the compiled JAR, eliminating build tools and minimizing container footprint.

## 2. Running Locally

Requires **Docker** and **Docker Compose** exclusively (No Java or Maven needed on host).

```bash
git clone <repo-url>
cd taskflow
cp .env.example .env
docker compose up --build
```
The API is available at `http://localhost:4000`.

## 3. Running Migrations

Migrations **run automatically** on container startup. Flyway executes all `.sql` scripts located in `backend/src/main/resources/db/migration/` the moment the Spring application context boots, verifying schemas before endpoints accept connections.

## 4. Test Credentials

The database is seeded via Flyway. You can test authorization instantly using:
- **Email:** `test@example.com`
- **Password:** `password123`

## 5. API Reference

All backend validation logic, REST endpoints, and security implementations correspond to the assignment spec. To easily test the API, import the `TaskFlow.postman_collection.json` file found in the root repository directly into **Postman**. The collection utilizes Postman Environment variables to dynamically insert the Bearer token after running authentication requests.

## 6. What You'd Do With More Time

- **Integration Testing:** Expand the `@SpringBootTest` suites to exhaustively test access control bounds (verifying User A cannot delete User B's project).
- **Pagination & Sorting:** Introduce Spring Data `Pageable` on the `/tasks` endpoints.
- **Refresh Tokens:** Implement secure OAuth-like refresh tokens, minimizing the shelf-life of standard JWTs to 15 minutes to lessen risks of intercepted tokens.
