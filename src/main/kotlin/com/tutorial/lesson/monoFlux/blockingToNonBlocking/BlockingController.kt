// TODO: Step 8 - Go to lesson.monoFlux.blockingToNonBlocking
// Tutorial: TUTORIAL_STEPS.md#step-8-go-to-lessmonofluxblockingtononblocking
package com.tutorial.lesson.monoFlux.blockingToNonBlocking

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import java.time.Duration

/**
 * Lesson 5 - Blocking to Non-Blocking
 * Demonstrates how to bridge blocking and non-blocking code in reactive applications.
 *
 * Key Concepts:
 * - fromCallable: Wrap blocking callable execution
 * - fromSupplier: Wrap blocking supplier execution
 * - fromRunnable: Wrap blocking runnable execution
 * - subscribeOn: Specify where upstream operations run
 * - publishOn: Specify where downstream operations run
 * - Important: Never block in reactive pipelines!
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/blocking")
@Tag(
    name = "Lesson 5 - Blocking to Non-Blocking",
    description = """Bridging blocking and non-blocking code in reactive applications.
    |Critical for integrating blocking libraries (JDBC, FS, network) into reactive pipelines.
    |Key rule: Use fromCallable/fromSupplier for blocking code with subscribeOn to move off event loop."""
)
class BlockingController {

    // ========== fromCallable ==========
    // TODO: Step 8.3.1 - fromCallable - Wrap Blocking Code
    // GET http://localhost:8080/api/lesson/monoFlux/blocking/from-callable?value=42

    @GetMapping("/from-callable")
    @Operation(
        summary = "fromCallable - Wrap blocking computation",
        description = """Demonstrates fromCallable for wrapping blocking code.
        |fromCallable { block } - executes the blocking callable on a specified scheduler.
        |Returns Mono<T> that emits the result when the callable completes.
        |IMPORTANT: Always use subscribeOn with fromCallable to avoid blocking the event loop!"""
    )
    fun fromCallable(
        @Parameter(description = "Value to compute", example = "42")
        @RequestParam(defaultValue = "42") value: Int
    ): Mono<String> {
        return Mono.fromCallable {
            // Simulate blocking computation
            println("[Thread: ${Thread.currentThread().name}] Executing blocking computation...")
            Thread.sleep(100) // Simulate blocking work
            val result = value * 2
            "Computed: $result"
        }
            .subscribeOn(Schedulers.boundedElastic()) // Run on separate thread pool
    }

    @GetMapping("/from-callable-db")
    @Operation(
        summary = "fromCallable - Simulate blocking database call",
        description = """Real-world example: Wrapping a blocking database call.
        |Many database drivers (JDBC) are blocking. Use fromCallable with subscribeOn.
        |This pattern allows integrating blocking databases into reactive pipelines.
        |boundedElastic() scheduler is designed for blocking I/O operations."""
    )
    fun fromCallableDb(
        @Parameter(description = "User ID to fetch", example = "123")
        @RequestParam(defaultValue = "123") userId: Long
    ): Mono<Map<String, Any>> {
        return Mono.fromCallable {
            // Simulate blocking database query
            println("[Thread: ${Thread.currentThread().name}] Querying database for user $userId...")
            Thread.sleep(200) // Simulate DB query latency
            mapOf<String, Any>(
                "id" to userId,
                "name" to "User $userId",
                "email" to "user$userId@example.com"
            )
        }
            .subscribeOn(Schedulers.boundedElastic())
    }

    // ========== fromSupplier ==========

    @GetMapping("/from-supplier")
    @Operation(
        summary = "fromSupplier - Wrap blocking supplier",
        description = """Demonstrates fromSupplier for wrapping blocking supplier code.
        |fromSupplier { block } - similar to fromCallable but doesn't throw checked exceptions.
        |Use when your blocking code doesn't throw checked exceptions.
        |Must still use subscribeOn to avoid blocking the event loop!"""
    )
    fun fromSupplier(
        @Parameter(description = "Item name", example = "Widget")
        @RequestParam(defaultValue = "Widget") item: String
    ): Mono<String> {
        return Mono.fromSupplier {
            // Simulate blocking file read or API call
            println("[Thread: ${Thread.currentThread().name}] Fetching $item from external source...")
            Thread.sleep(150)
            "Retrieved: $item"
        }
            .subscribeOn(Schedulers.boundedElastic())
    }

    // ========== fromRunnable ==========

    @GetMapping("/from-runnable")
    @Operation(
        summary = "fromRunnable - Wrap blocking action",
        description = """Demonstrates fromRunnable for wrapping blocking code that returns nothing.
        |fromRunnable { block } - executes a blocking action, completes when done.
        |Returns Mono<Void> that completes when the runnable finishes.
        |Useful for side effects like logging, metrics, file writes."""
    )
    fun fromRunnable(
        @Parameter(description = "Message to log", example = "Important event")
        @RequestParam(defaultValue = "Important event") message: String
    ): Mono<String> {
        return Mono.fromRunnable<Void> {
            // Simulate blocking logging operation
            println("[Thread: ${Thread.currentThread().name}] Logging: $message")
            Thread.sleep(50)
            println("[Thread: ${Thread.currentThread().name}] Log written successfully")
        }
            .subscribeOn(Schedulers.boundedElastic())
            .then(Mono.just("Action completed: $message"))
    }

    // ========== subscribeOn vs publishOn ==========
    // TODO: Step 8.3.3 - subscribeOn vs publishOn
    // GET http://localhost:8080/api/lesson/monoFlux/blocking/subscribe-on
    // GET http://localhost:8080/api/lesson/monoFlux/blocking/publish-on

    @GetMapping("/subscribe-on")
    @Operation(
        summary = "subscribeOn - Control upstream execution",
        description = """Demonstrates subscribeOn for controlling where upstream work happens.
        |subscribeOn(scheduler) affects the source and all upstream operators.
        |No matter where you place it in the chain, it affects the entire upstream.
        |Use this to move blocking code to a separate thread pool."""
    )
    fun subscribeOn(): Flux<String> {
        return Flux.create { sink ->
            println("[Source] Thread: ${Thread.currentThread().name}")
            sink.next("Item 1")
            sink.next("Item 2")
            sink.complete()
        }
            .doOnNext { println("[map] Thread: ${Thread.currentThread().name}, value: $it") }
            .map { it.uppercase() }
            .subscribeOn(Schedulers.boundedElastic()) // Affects source and upstream
    }

    @GetMapping("/publish-on")
    @Operation(
        summary = "publishOn - Control downstream execution",
        description = """Demonstrates publishOn for controlling where downstream work happens.
        |publishOn(scheduler) affects operators AFTER its position in the chain.
        |Can be used multiple times to switch execution context mid-stream.
        |Use this to move CPU-intensive work to a different scheduler."""
    )
    fun publishOn(): Flux<String> {
        return Flux.range(1, 3)
            .doOnNext { println("[Before publishOn] Thread: ${Thread.currentThread().name}, value: $it") }
            .publishOn(Schedulers.boundedElastic()) // Switches context for operators below
            .doOnNext { println("[After publishOn] Thread: ${Thread.currentThread().name}, value: $it") }
            .map { "Item $it" }
    }

    @GetMapping("/both-schedulers")
    @Operation(
        summary = "Combining subscribeOn and publishOn",
        description = """Demonstrates using both subscribeOn and publishOn together.
        |subscribeOn: Controls where the source emits (upstream)
        |publishOn: Controls where subsequent operators execute (downstream)
        |This combination allows fine-grained control over thread usage."""
    )
    fun bothSchedulers(): Flux<String> {
        return Flux.create<Int> { sink ->
                println("[Source] Thread: ${Thread.currentThread().name}")
                sink.next(1)
                sink.next(2)
                sink.complete()
            }
            .subscribeOn(Schedulers.parallel()) // Source runs on parallel scheduler
            .doOnNext { println("[Step 1] Thread: ${Thread.currentThread().name}, value: $it") }
            .publishOn(Schedulers.boundedElastic()) // Switch for operators below
            .doOnNext { println("[Step 2] Thread: ${Thread.currentThread().name}, value: $it") }
            .map { "Processed: $it" }
    }

    // ========== Common Pitfalls ==========

    @GetMapping("/pitfall-blocking-in-operator")
    @Operation(
        summary = "Pitfall: Blocking in operator",
        description = """Demonstrates the WRONG way - blocking inside a reactive operator.
        |BAD: Never call .block() or perform blocking operations directly in map/flatMap!
        |This blocks the event loop thread and can cause performance issues.
        |Notice the thread name - it's an event loop thread being blocked!"""
    )
    fun pitfallBlockingInOperator(
        @Parameter(description = "Whether to do it wrong (for demo)", example = "true")
        @RequestParam(defaultValue = "true") doWrong: Boolean
    ): Mono<String> {
        return if (doWrong) {
            Mono.just("value")
                .map {
                    println("[Thread: ${Thread.currentThread().name}] WARNING: Blocking in map!")
                    Thread.sleep(500) // BAD: Blocks the event loop!
                    "processed-$it"
                }
        } else {
            Mono.fromCallable {
                println("[Thread: ${Thread.currentThread().name}] GOOD: Separate thread")
                Thread.sleep(500)
                "processed-value"
            }.subscribeOn(Schedulers.boundedElastic())
        }
    }

    @GetMapping("/best-practice-file-read")
    @Operation(
        summary = "Best practice: Wrapping blocking file read",
        description = """Best practice example: Wrapping a blocking file I/O operation.
        |File I/O is typically blocking. Use fromCallable with subscribeOn.
        |This keeps the event loop free while the file is being read."""
    )
    fun bestPracticeFileRead(): Mono<Map<String, Any>> {
        return Mono.fromCallable {
            // Simulate reading a file (blocking operation)
            println("[Thread: ${Thread.currentThread().name}] Reading file...")
            Thread.sleep(300)
            // In real code: Files.readString(Path.of("data.txt"))
            val content = "File content loaded at ${System.currentTimeMillis()}"
            mapOf<String, Any>(
                "filename" to "data.txt",
                "size" to content.length,
                "content" to content
            )
        }
            .subscribeOn(Schedulers.boundedElastic())
            .doOnSubscribe { println("Subscribing to file read...") }
    }

    // ========== Parallel Processing ==========
    // TODO: Step 8.3.4 - Run Blocking Tasks in Parallel
    // GET http://localhost:8080/api/lesson/monoFlux/blocking/parallel-blocking-tasks

    @GetMapping("/parallel-blocking-tasks")
    @Operation(
        summary = "Run blocking tasks in parallel",
        description = """Demonstrates running multiple blocking tasks in parallel.
        |Each fromCallable runs on a separate thread from boundedElastic pool.
        |Mono.zip waits for all tasks to complete and combines results.
        |Much faster than running blocking tasks sequentially!"""
    )
    fun parallelBlockingTasks(): Mono<Map<String, String>> {
        val task1 = Mono.fromCallable {
            Thread.sleep(200)
            "Task 1 result"
        }.subscribeOn(Schedulers.boundedElastic())

        val task2 = Mono.fromCallable {
            Thread.sleep(200)
            "Task 2 result"
        }.subscribeOn(Schedulers.boundedElastic())

        val task3 = Mono.fromCallable {
            Thread.sleep(200)
            "Task 3 result"
        }.subscribeOn(Schedulers.boundedElastic())

        return Mono.zip(task1, task2, task3)
            .map { tuple ->
                mapOf(
                    "task1" to tuple.t1,
                    "task2" to tuple.t2,
                    "task3" to tuple.t3
                )
            }
    }
}
