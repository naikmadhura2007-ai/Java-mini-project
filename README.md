# SkillBridge 2.0

A Java Spring Boot application (`Spring Boot 4.2.0`).

## Tech Stack

- **Java** (`java.version`: `17`, verified with JDK `26.0.1`)
- **Spring Boot** `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`)
- **Database & Tooling:** H2 (`h2`, `spring-boot-h2console`), Spring Boot DevTools, Lombok
- **Build Tool:** Apache Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Getting Started (Windows)

Run tests:

```powershell
.\mvnw.cmd test
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

## REST API

### Health Check

- **Endpoint:** `GET /api/health`
- **Controller:** `com.example.Spring.controller.HomeController`
- **Response (`200 OK`, `application/json`):**

```json
{
  "application": "SkillBridge",
  "status": "Running",
  "message": "Welcome to SkillBridge 2.0"
}
```

## Recent GitHub Activity

<!-- AUTO-UPDATE:START -->
- **Latest Push Date:** 2026-12-11 12:21:58 UTC
- **Latest Commit Message:** Madhura naik

### 5 Most Recent Commits

- `ac0e6e9` (2026-12-11) — Madhura naik (*Madhura Vivekanand Naik*)
- `03fc2a2` (2026-12-03) — commit (*Madhura Vivekanand Naik*)
<!-- AUTO-UPDATE:END -->
