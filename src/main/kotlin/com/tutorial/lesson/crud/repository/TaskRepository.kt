package com.tutorial.lesson.crud.repository

import com.tutorial.lesson.crud.entity.Task
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

@Repository
interface TaskRepository : ReactiveCrudRepository<Task, Long> {
    fun findByCompleted(completed: Boolean): Flux<Task>
    fun findByTitleContainingIgnoreCase(title: String): Flux<Task>
}
