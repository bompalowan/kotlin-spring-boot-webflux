# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **Spring Boot 3.5 reactive web application** demonstrating Project Reactor patterns, R2DBC database access, and external API integration. It serves as a tutorial project for learning reactive programming with Spring WebFlux.

**Tech Stack:**
- **Spring Boot 3.5.10-SNAPSHOT** with Spring WebFlux (non-blocking)
- **Kotlin 1.9.25** with Spring plugin
- **Project Reactor** (Mono/Flux) for reactive streams
- **R2DBC** (Reactive Relational Database Connectivity) with H2 file-based database
- **OpenAPI/Swagger** for API documentation

## Build Commands

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run tests
./gradlew test

# Clean build
./gradlew clean build
```

**Important:** Java 21 toolchain is required (configured in build.gradle).

## Development Workflow

### Starting the Application

The application optionally uses **Smocker** (a mock server) for external API integration:

```bash
# Start Smocker (optional, for downstream API mocking)
docker-compose up -d smocker
./init-smocker-mocks.sh

# Run the Spring Boot app
./gradlew bootRun

# Access Swagger UI
open http://localhost:8080/swagger-ui.html

# Access Smocker Admin (if running)
open http://localhost:8082
```

### Database

- **Type:** H2 file-based database (R2DBC)
- **Location:** `./data/tasks` (created automatically)
- **Schema:** Auto-initialized via `src/main/resources/schema.sql`
- **Reinit:** Schema runs on every startup (`spring.sql.init.mode=always`)

## Architecture

### Component Structure

The codebase is organized into **five component scan packages** (configured in `Reactiveweb2Application.kt:8-14`):

```
com.tutorial.reactiveweb2  # Main application + Task CRUD
com.tutorial.session1      # Basic reactive concepts (Mono demos)
com.tutorial.session2      # Reactive streams (Flux demos)
com.tutorial.session3      # Error handling patterns
com.tutorial.downstream    # External API integration
```

### Layered Architecture (reactiveweb2 package)

```
Controller (TaskController) → Service (TaskService) → Repository (TaskRepository)
     ↓                           ↓                          ↓
  REST API                   Business Logic            R2DBC Database
```

**Key pattern:** All layers return reactive types (`Mono<T>` for single items, `Flux<T>` for streams). Operations are non-blocking and composed using Reactor operators.

### External API Integration (downstream package)

Demonstrates WebClient usage with Smocker mocking:

- **DownstreamApiClient:** WebClient-based HTTP client with timeout, fallback, and error handling
- **DownstreamService:** Service layer that composes multiple API calls
- **Pattern:** Uses `zipWith()` to combine multiple reactive streams into enriched data

**Error handling pattern:** `.onErrorResume()` provides fallback values when external APIs fail.

### Key Reactive Patterns

1. **Repository pattern:** Extend `ReactiveCrudRepository<Entity, ID>` for reactive CRUD
2. **Partial updates:** Use `findById().flatMap()` with Kotlin `copy()` for field updates
3. **Composition:** Use `zipWith()`, `flatMap()`, `collectList()` to combine streams
4. **Error handling:** `.onErrorResume()` for fallbacks, `.doOnError()` for logging
5. **Search:** Custom query methods in repository (e.g., `findByTitleContainingIgnoreCase`)

### Task API Endpoints

Base path: `/api/tasks`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | List all tasks (optional `?completed=true/false` filter) |
| GET | `/api/tasks/{id}` | Get single task by ID |
| GET | `/api/tasks/search?title={query}` | Search tasks by title (case-insensitive) |
| POST | `/api/tasks` | Create new task |
| PUT | `/api/tasks/{id}` | Update task (partial updates supported) |
| DELETE | `/api/tasks/{id}` | Delete single task |
| DELETE | `/api/tasks` | Delete all tasks |

## Configuration

**Application properties** (`src/main/resources/application.properties`):
- **R2DBC URL:** `r2dbc:h2:file:///./data/tasks`
- **Downstream API:** `downstream.api.base-url` (default: `http://localhost:8180`)
- **Timeout:** `downstream.api.timeout` (default: 5000ms)
- **Swagger UI:** `/swagger-ui.html`

## Testing

- **Framework:** JUnit 5 with Jupiter
- **Reactive testing:** Reactor Test utilities
- **Test location:** `src/test/kotlin/`
- **Current:** Basic context loading test

## Files to Understand First

1. `Reactiveweb2Application.kt` - Entry point and component scanning configuration
2. `TaskController.kt` - Full REST API with comprehensive Swagger annotations
3. `TaskService.kt` - Business logic showing reactive patterns
4. `TaskRepository.kt` - Reactive repository with custom queries
5. `DownstreamApiClient.kt` - WebClient usage with error handling
6. `DownstreamService.kt` - Reactive stream composition with `zipWith()`

## Important Notes

- **Reactive throughout:** All database and network operations are non-blocking
- **No blocking calls:** Never call `.block()` on Mono/Flux in controllers
- **Kotlin data classes:** Entities use `copy()` for immutable updates
- **Swagger-first:** Comprehensive OpenAPI annotations for documentation
- **Snapshot dependency:** Uses Spring Boot snapshot for latest features
