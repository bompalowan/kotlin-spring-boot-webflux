package com.tutorial.lesson.crud.entity

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tasks")
@Schema(
    description = "Task entity representing a single task in the system",
    example = """{"id": 1, "title": "Buy groceries", "description": "Milk, eggs, bread", "completed": false, "createdAt": "2026-01-09T10:30:00", "updatedAt": "2026-01-09T10:30:00"}"""
)
data class Task(
    @Id
    @Schema(
        description = "Unique identifier for the task (auto-generated)",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val id: Long? = null,

    @Schema(
        description = "The title of the task",
        example = "Buy groceries",
        required = true,
        maxLength = 255
    )
    val title: String,

    @Schema(
        description = "Optional detailed description of the task",
        example = "Milk, eggs, bread, and vegetables from the supermarket",
        nullable = true
    )
    val description: String? = null,

    @Schema(
        description = "Completion status of the task",
        example = "false",
        defaultValue = "false"
    )
    val completed: Boolean = false,

    @Schema(
        description = "Timestamp when the task was created",
        example = "2026-01-09T10:30:00",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Schema(
        description = "Timestamp when the task was last updated",
        example = "2026-01-09T15:45:00",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
