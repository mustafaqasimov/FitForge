# FitForge Backend

Java 21 / Spring Boot 4 / PostgreSQL 16 REST API for **FitForge** — a workout logging, routine planning, exercise library, nutrition, body metrics, and analytics platform.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot 4.0.9 (WebMVC, Security, Data JPA, Validation, Actuator)
- **Database & Migrations:** PostgreSQL 16, Flyway (`V1`–`V8`), Hibernate ORM (`ddl-auto: validate`)
- **Authentication:** `com.auth0:java-jwt` (HS256 with `kid` key rotation support), `HttpOnly` rotating refresh tokens, immediate access-token JTI & `token_version` revocation
- **Mapping & API Docs:** MapStruct, Springdoc OpenAPI 3 / Swagger UI (`/swagger-ui/index.html`)
- **Observability:** Spring Boot Actuator (`/actuator/health`, `/actuator/metrics`), Micrometer counters, SLF4J `MDC` correlation ID (`X-Request-Id`)

## Quick Start

1. **Start PostgreSQL:**
   ```sh
   docker compose up -d postgres
   ```
2. **Configure environment (optional for local `dev` profile, required for `prod`):**
   Copy `.env.example` to `.env` and adjust `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (minimum 32 chars), and `CORS_ALLOWED_ORIGINS`.
3. **Run tests & start server:**
   ```sh
   ./mvnw verify
   ./mvnw spring-boot:run
   ```
   Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`.

## Architecture & Security Highlights
- **Normalized Relational Schema:** Separate Flyway-managed tables for `users`, `refresh_tokens`, `revoked_access_tokens`, `exercises` (35 seeded exercises), `routines`, `routine_exercises`, `workout_sessions`, `session_exercises`, `workout_sets`, `personal_records`, `daily_nutrition_logs`, and `body_weight_logs` with foreign keys and query indexes.
- **Password & Token Security:** Passwords are pre-hashed with SHA-256 (Base64-encoded to avoid BCrypt's 72-byte limit and raw NUL bytes) before BCrypt cost 12. Refresh tokens use 384-bit random opaque values stored as SHA-256 hashes with family-based reuse detection.
- **Immediate Revocation & Key Rotation:** `POST /api/v1/auth/logout` revokes the current access token JTI and refresh family; `POST /api/v1/auth/logout-all` increments `token_version` to invalidate all active sessions across devices. `JwtService` supports `JWT_KEY_ID` (`kid`) and `previousSecret`/`previousKeyId` for zero-downtime secret rotation.
- **Trusted Proxy Rate Limiting:** `RateLimitingFilter` limits `POST /api/v1/auth/login` and `/register` to 10 requests/minute per client IP and only trusts `X-Forwarded-For` from configured `TRUSTED_PROXIES` (`server.forward-headers-strategy=framework`).
- **Scheduled Cleanup:** `TokenCleanupJob` runs hourly to purge expired `revoked_access_tokens`, stale `refresh_tokens`, and expired rate-limit buckets.
- **GDPR User Lifecycle:** `GET /api/v1/users/me/export` exports all user data as JSON, and `DELETE /api/v1/users/me` permanently removes the account and cascades associated records.
