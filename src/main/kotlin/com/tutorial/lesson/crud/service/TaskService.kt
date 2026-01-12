package com.tutorial.lesson.crud.service

import com.tutorial.lesson.crud.dto.CreateTaskRequest
import com.tutorial.lesson.crud.dto.UpdateTaskRequest
import com.tutorial.lesson.crud.entity.Task
import com.tutorial.lesson.crud.repository.TaskRepository
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.LocalDateTime

@Service
class TaskService(private val taskRepository: TaskRepository) {

    fun getAllTasks(): Flux<Task> {
        return taskRepository.findAll()
    }

    fun getTaskById(id: Long): Mono<Task> {
        return taskRepository.findById(id)
    }

    fun getTasksByCompleted(completed: Boolean): Flux<Task> {
        return taskRepository.findByCompleted(completed)
    }

    fun searchTasksByTitle(title: String): Flux<Task> {
        return taskRepository.findByTitleContainingIgnoreCase(title)
    }

    fun createTask(request: CreateTaskRequest): Mono<Task> {
        val task = Task(
            title = request.title,
            description = request.description,
            completed = false,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        return taskRepository.save(task)
    }

    fun updateTask(id: Long, request: UpdateTaskRequest): Mono<Task> {
        return taskRepository.findById(id)
            .flatMap { existingTask ->
                val updatedTask = existingTask.copy(
                    title = request.title ?: existingTask.title,
                    description = request.description ?: existingTask.description,
                    completed = request.completed ?: existingTask.completed,
                    updatedAt = LocalDateTime.now()
                )
                taskRepository.save(updatedTask)
            }
    }

    fun deleteTask(id: Long): Mono<Void> {
        return taskRepository.deleteById(id)
    }

    fun deleteAllTasks(): Mono<Void> {
        return taskRepository.deleteAll()
    }
}
