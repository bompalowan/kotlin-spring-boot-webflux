package com.tutorial.lesson.crud.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(
    description = "Request body for creating a new task",
    example = """{"title": "Buy groceries", "description": "Milk, eggs, bread, and vegetables"}"""
)
data class CreateTaskRequest(
    @Schema(
        description = "The title of the task",
        example = "Buy groceries",
        required = true,
        minLength = 1,
        maxLength = 255
    )
    val title: String,

    @Schema(
        description = "Optional detailed description of the task",
        example = "Milk, eggs, bread, and vegetables from the supermarket",
        required = false,
        nullable = true
    )
    val description: String? = null
)
