package com.tutorial.lesson.crud.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(
    description = "Request body for updating an existing task. All fields are optional.",
    example = """{"title": "Buy groceries (updated)", "description": "Updated description", "completed": true}"""
)
data class UpdateTaskRequest(
    @Schema(
        description = "Updated title for the task",
        example = "Buy groceries and cook dinner",
        required = false,
        nullable = true,
        minLength = 1,
        maxLength = 255
    )
    val title: String? = null,

    @Schema(
        description = "Updated description for the task",
        example = "Updated shopping list: Milk, eggs, bread, chicken, and vegetables",
        required = false,
        nullable = true
    )
    val description: String? = null,

    @Schema(
        description = "Mark the task as completed or incomplete",
        example = "true",
        required = false,
        nullable = true
    )
    val completed: Boolean? = null
)
