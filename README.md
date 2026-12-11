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
- **Latest Push Date:** _Pending first GitHub Actions run on `main`_
- **Latest Commit Message:** _Pending first GitHub Actions run on `main`_

### 5 Most Recent Commits

_This section updates automatically via GitHub Actions on every push to `main`._
<!-- AUTO-UPDATE:END -->
