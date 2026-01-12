# Task Management API

A reactive Spring Boot application for task management with H2 database (SQLite-like behavior).

## Database Configuration

The application uses R2DBC with H2 database in file mode for persistent storage. The database file is created at `./data/tasks`.

## Project Structure

```
src/main/kotlin/com/tutorial/reactiveweb2/
├── config/
│   └── DatabaseConfig.kt         # Database initialization configuration
├── controller/
│   └── TaskController.kt         # REST API endpoints
├── dto/
│   ├── CreateTaskRequest.kt      # Request DTO for creating tasks
│   └── UpdateTaskRequest.kt      # Request DTO for updating tasks
├── entity/
│   └── Task.kt                   # Task entity
├── repository/
│   └── TaskRepository.kt         # Reactive repository interface
└── service/
    └── TaskService.kt            # Business logic layer
```

## Task Entity

```kotlin
data class Task(
    val id: Long? = null,
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
```

## API Endpoints

### Get All Tasks
```
GET /api/tasks
```
Query Parameters:
- `completed` (optional): Filter by completion status (true/false)

### Get Task by ID
```
GET /api/tasks/{id}
```

### Search Tasks by Title
```
GET /api/tasks/search?title={searchTerm}
```

### Create Task
```
POST /api/tasks
Content-Type: application/json

{
  "title": "Task title",
  "description": "Task description (optional)"
}
```

### Update Task
```
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Updated title (optional)",
  "description": "Updated description (optional)",
  "completed": true (optional)
}
```

### Delete Task
```
DELETE /api/tasks/{id}
```

### Delete All Tasks
```
DELETE /api/tasks
```

## Running the Application

### Using Gradle Wrapper
```bash
./gradlew bootRun
```

### Using IDE
Run the `Reactiveweb2Application.kt` main class

The application will start on `http://localhost:8080`

## Example Usage with cURL

### Create a task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy groceries","description":"Milk, eggs, bread"}'
```

### Get all tasks
```bash
curl http://localhost:8080/api/tasks
```

### Get completed tasks only
```bash
curl http://localhost:8080/api/tasks?completed=true
```

### Update a task
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{"completed":true}'
```

### Search tasks by title
```bash
curl "http://localhost:8080/api/tasks/search?title=groceries"
```

### Delete a task
```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

## Technology Stack

- **Kotlin** - Programming language
- **Spring Boot 3.5** - Application framework
- **Spring WebFlux** - Reactive web framework
- **Spring Data R2DBC** - Reactive database access
- **H2 Database** - Embedded database (file mode)
- **Project Reactor** - Reactive programming library

## Dependencies

All dependencies are managed in `build.gradle`:
- `spring-boot-starter-webflux` - Reactive web support
- `spring-boot-starter-data-r2dbc` - Reactive database support
- `r2dbc-h2` - R2DBC driver for H2 database
- `reactor-kotlin-extensions` - Kotlin extensions for Reactor
- `kotlinx-coroutines-reactor` - Coroutines support for Reactor

