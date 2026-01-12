// TODO: Step 3 - Go to lesson.crud
// Tutorial: TUTORIAL_STEPS.md#step-3-go-to-lessoncrud
package com.tutorial.lesson.crud.controller

import com.tutorial.lesson.crud.dto.CreateTaskRequest
import com.tutorial.lesson.crud.dto.UpdateTaskRequest
import com.tutorial.lesson.crud.entity.Task
import com.tutorial.lesson.crud.service.TaskService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/api/lesson/crud/tasks")
@Tag(
    name = "Lesson 1 - CRUD",
    description = "RESTful API endpoints for managing tasks. Demonstrates reactive CRUD operations with Mono and Flux return types."
)
class TaskController(private val taskService: TaskService) {

    // TODO: Step 3.2.1 - Create a Task
    // POST http://localhost:8080/api/lesson/crud/tasks
    // TODO: Step 3.2.2 - Get All Tasks
    // GET http://localhost:8080/api/lesson/crud/tasks

    @GetMapping
    @Operation(
        summary = "Get all tasks",
        description = "Retrieve all tasks from the database. Optionally filter by completion status using the 'completed' query parameter. Returns a Flux<Task> for streaming multiple items.",
        parameters = [
            Parameter(
                name = "completed",
                description = "Filter tasks by completion status. Use 'true' for completed tasks, 'false' for incomplete tasks, or omit to get all tasks.",
                required = false,
                example = "false"
            )
        ]
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved tasks",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Task::class),
                    examples = [
                        ExampleObject(
                            name = "Multiple Tasks",
                            value = """[
                                {
                                    "id": 1,
                                    "title": "Buy groceries",
                                    "description": "Milk, eggs, bread",
                                    "completed": false,
                                    "createdAt": "2026-01-09T10:30:00",
                                    "updatedAt": "2026-01-09T10:30:00"
                                },
                                {
                                    "id": 2,
                                    "title": "Complete project report",
                                    "description": "Finish the quarterly report",
                                    "completed": true,
                                    "createdAt": "2026-01-08T09:15:00",
                                    "updatedAt": "2026-01-09T14:20:00"
                                }
                            ]"""
                        )
                    ]
                )]
            )
        ]
    )
    fun getAllTasks(
        @Parameter(description = "Filter by completion status", example = "false")
        @RequestParam(required = false) completed: Boolean?
    ): Flux<Task> {
        return if (completed != null) {
            taskService.getTasksByCompleted(completed)
        } else {
            taskService.getAllTasks()
        }
    }

    @GetMapping("/{id}")
    // TODO: Step 3.2.3 - Get One Task
    // GET http://localhost:8080/api/lesson/crud/tasks/1
    @Operation(
        summary = "Get task by ID",
        description = "Retrieve a specific task by its unique identifier. Returns a Mono<Task> for a single async result.",
        parameters = [
            Parameter(
                name = "id",
                description = "Unique identifier of the task",
                required = true,
                example = "1"
            )
        ]
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Task found successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Task::class),
                    examples = [
                        ExampleObject(
                            name = "Task Details",
                            value = """{
                                "id": 1,
                                "title": "Buy groceries",
                                "description": "Milk, eggs, bread, and vegetables",
                                "completed": false,
                                "createdAt": "2026-01-09T10:30:00",
                                "updatedAt": "2026-01-09T10:30:00"
                            }"""
                        )
                    ]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Task not found",
                content = [Content()]
            )
        ]
    )
    fun getTaskById(
        @Parameter(description = "Task ID", example = "1")
        @PathVariable id: Long
    ): Mono<ResponseEntity<Task>> {
        return taskService.getTaskById(id)
            .map { task -> ResponseEntity.ok(task) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @GetMapping("/search")
    @Operation(
        summary = "Search tasks by title",
        description = "Search for tasks containing the specified text in their title. The search is case-insensitive. Demonstrates custom repository query methods in R2DBC.",
        parameters = [
            Parameter(
                name = "title",
                description = "Search term to find in task titles (case-insensitive)",
                required = true,
                example = "groceries"
            )
        ]
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Search completed successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Task::class),
                    examples = [
                        ExampleObject(
                            name = "Search Results",
                            value = """[
                                {
                                    "id": 1,
                                    "title": "Buy groceries",
                                    "description": "Milk, eggs, bread",
                                    "completed": false,
                                    "createdAt": "2026-01-09T10:30:00",
                                    "updatedAt": "2026-01-09T10:30:00"
                                }
                            ]"""
                        )
                    ]
                )]
            )
        ]
    )
    fun searchTasks(
        @Parameter(description = "Search term for task title", example = "groceries")
        @RequestParam title: String
    ): Flux<Task> {
        return taskService.searchTasksByTitle(title)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create a new task",
        description = "Create a new task with the provided title and optional description. The task will be created with 'completed' status set to false by default. Demonstrates Mono<Task> return type for single item creation.",
        requestBody = io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Task details to create",
            required = true,
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CreateTaskRequest::class),
                examples = [
                    ExampleObject(
                        name = "Simple Task",
                        value = """{"title": "Buy groceries"}"""
                    ),
                    ExampleObject(
                        name = "Task with Description",
                        value = """{"title": "Buy groceries", "description": "Milk, eggs, bread, and vegetables from the supermarket"}"""
                    )
                ]
            )]
        )
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "201",
                description = "Task created successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Task::class),
                    examples = [
                        ExampleObject(
                            name = "Created Task",
                            value = """{
                                "id": 1,
                                "title": "Buy groceries",
                                "description": "Milk, eggs, bread, and vegetables",
                                "completed": false,
                                "createdAt": "2026-01-09T10:30:00",
                                "updatedAt": "2026-01-09T10:30:00"
                            }"""
                        )
                    ]
                )]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid request body",
                content = [Content()]
            )
        ]
    )
    fun createTask(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Task creation details"
        )
        @RequestBody request: CreateTaskRequest
    ): Mono<Task> {
        return taskService.createTask(request)
    }

    @PutMapping("/{id}")
    // TODO: Step 3.2.4 - Update a Task
    // PUT http://localhost:8080/api/lesson/crud/tasks/1
    @Operation(
        summary = "Update an existing task",
        description = "Update one or more fields of an existing task. All fields in the request body are optional. Only the provided fields will be updated. Demonstrates reactive patterns with flatMap for async composition.",
        parameters = [
            Parameter(
                name = "id",
                description = "Unique identifier of the task to update",
                required = true,
                example = "1"
            )
        ],
        requestBody = io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Fields to update. All fields are optional.",
            required = true,
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = UpdateTaskRequest::class),
                examples = [
                    ExampleObject(
                        name = "Mark as Completed",
                        value = """{"completed": true}"""
                    ),
                    ExampleObject(
                        name = "Update Title and Description",
                        value = """{"title": "Buy groceries and cook dinner", "description": "Updated shopping list with dinner ingredients"}"""
                    ),
                    ExampleObject(
                        name = "Complete Update",
                        value = """{"title": "Buy groceries (updated)", "description": "Updated description", "completed": true}"""
                    )
                ]
            )]
        )
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Task updated successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Task::class),
                    examples = [
                        ExampleObject(
                            name = "Updated Task",
                            value = """{
                                "id": 1,
                                "title": "Buy groceries (updated)",
                                "description": "Updated shopping list",
                                "completed": true,
                                "createdAt": "2026-01-09T10:30:00",
                                "updatedAt": "2026-01-09T15:45:00"
                            }"""
                        )
                    ]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Task not found",
                content = [Content()]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid request body",
                content = [Content()]
            )
        ]
    )
    fun updateTask(
        @Parameter(description = "Task ID", example = "1")
        @PathVariable id: Long,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Task update details"
        )
        @RequestBody request: UpdateTaskRequest
    ): Mono<ResponseEntity<Task>> {
        return taskService.updateTask(id, request)
            .map { task -> ResponseEntity.ok(task) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // TODO: Step 3.2.5 - Delete a Task
    // DELETE http://localhost:8080/api/lesson/crud/tasks/1
    @Operation(
        summary = "Delete a task",
        description = "Delete a specific task by its unique identifier. This operation cannot be undone. Returns Mono<Void> when complete.",
        parameters = [
            Parameter(
                name = "id",
                description = "Unique identifier of the task to delete",
                required = true,
                example = "1"
            )
        ]
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "204",
                description = "Task deleted successfully",
                content = [Content()]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Task not found",
                content = [Content()]
            )
        ]
    )
    fun deleteTask(
        @Parameter(description = "Task ID", example = "1")
        @PathVariable id: Long
    ): Mono<Void> {
        return taskService.deleteTask(id)
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete all tasks",
        description = "Delete all tasks from the database. This operation cannot be undone. Use with caution!",
        deprecated = false
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "204",
                description = "All tasks deleted successfully",
                content = [Content()]
            )
        ]
    )
    fun deleteAllTasks(): Mono<Void> {
        return taskService.deleteAllTasks()
    }
}
