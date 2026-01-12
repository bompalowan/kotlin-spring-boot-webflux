// TODO: Step 4 - Go to lesson.monoFlux.errorHandling
// Tutorial: TUTORIAL_STEPS.md#step-4-go-to-lessmonofluxerrorhandling
package com.tutorial.lesson.monoFlux.errorHandling

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Mono

/**
 * Lesson 5 - Error Handling in Reactive Streams
 * Demonstrates various error handling patterns in Project Reactor.
 *
 * Key Concepts:
 * - Reactive errors are terminal - once an error occurs, the stream ends
 * - Error handling operators allow recovery or fallback behavior
 * - onErrorResume: Resume with a fallback sequence
 * - onErrorReturn: Resume with a fallback value
 * - onErrorMap: Transform the exception to another type
 * - doOnError: Side effect when error occurs (logging, metrics)
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/errorHandling")
@Tag(
    name = "Lesson 5 - Error Handling",
    description = """Error handling patterns in reactive streams.
    |In reactive programming, errors are terminal events that propagate down the stream.
    |Error handling operators allow you to recover, fallback, or transform errors."""
)
class ErrorHandlingController {

    // TODO: Step 4.2.1 - onErrorResume - Provide Fallback
    // GET http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-resume?simulateError=true

    @GetMapping("/on-error-resume")
    @Operation(
        summary = "onErrorResume - Resume with fallback sequence",
        description = """Demonstrates onErrorResume for recovering from errors.
        |onErrorResume { fallback } - when an error occurs, executes the provided function to return a fallback Mono/Flux.
        |This is useful for providing default values or calling alternative services."""
    )
    fun onErrorResume(
        @Parameter(description = "Set to 'true' to simulate an error", example = "false")
        @RequestParam(defaultValue = "false") simulateError: Boolean
    ): Mono<String> {
        return if (simulateError) {
            Mono.error<String>(RuntimeException("Simulated error"))
                .onErrorResume { exception ->
                    // Resume with a fallback value
                    Mono.just("Error recovered using onErrorResume: ${exception.message}")
                }
        } else {
            Mono.just("Success!")
        }
    }

    @GetMapping("/on-error-return")
    // TODO: Step 4.2.2 - onErrorReturn - Simple Fallback
    // GET http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-return?simulateError=true
    @Operation(
        summary = "onErrorReturn - Resume with fallback value",
        description = """Demonstrates onErrorReturn for providing a simple fallback value.
        |onErrorReturn(value) - when any error occurs, emit the specified value instead.
        |Simpler than onErrorResume but less flexible (no access to the exception)."""
    )
    fun onErrorReturn(
        @Parameter(description = "Set to 'true' to simulate an error", example = "false")
        @RequestParam(defaultValue = "false") simulateError: Boolean
    ): Mono<String> {
        return if (simulateError) {
            Mono.error<String>(RuntimeException("Simulated error"))
                .onErrorReturn("Fallback value from onErrorReturn")
        } else {
            Mono.just("Success!")
        }
    }

    @GetMapping("/on-error-map")
    @Operation(
        summary = "onErrorMap - Transform exception",
        description = """Demonstrates onErrorMap for transforming one exception type to another.
        |onErrorMap { newException } - when an error occurs, wrap or transform it into a different exception.
        |Useful for adding context or converting technical exceptions to domain-specific ones."""
    )
    fun onErrorMap(
        @Parameter(description = "Set to 'true' to simulate an error", example = "false")
        @RequestParam(defaultValue = "false") simulateError: Boolean
    ): Mono<String> {
        return if (simulateError) {
            Mono.error<String>(RuntimeException("Simulated error"))
                .onErrorMap { exception ->
                    // Transform to a different exception type with additional context
                    IllegalStateException("Transformed error: ${exception.message}")
                }
                .onErrorResume { exception ->
                    // Handle the transformed exception and return a message
                    Mono.just("Caught transformed exception: ${exception.javaClass.simpleName} - ${exception.message}")
                }
        } else {
            Mono.just("Success!")
        }
    }

    @GetMapping("/do-on-error")
    @Operation(
        summary = "doOnError - Side effect on error",
        description = """Demonstrates doOnError for performing side effects when an error occurs.
        |doOnError { action } - executes the action (e.g., logging) but doesn't handle the error.
        |The error still propagates downstream. Use this for logging, metrics, etc."""
    )
    fun doOnError(
        @Parameter(description = "Set to 'true' to simulate an error", example = "false")
        @RequestParam(defaultValue = "false") simulateError: Boolean
    ): Mono<String> {
        return if (simulateError) {
            Mono.error<String>(RuntimeException("Simulated error"))
                .doOnError { exception ->
                    // Log the error, but don't handle it
                    println("ERROR LOGGED: ${exception.message}")
                }
        } else {
            Mono.just("Success!")
        }
    }

    @GetMapping("/fallback-cascade")
    @Operation(
        summary = "Multiple fallback strategies",
        description = """Demonstrates chaining multiple onErrorResume handlers.
        |You can chain multiple error handlers for different exception types.
        |The first matching handler is executed."""
    )
    fun fallbackCascade(
        @Parameter(description = "Type of error to simulate: 'none', 'illegal', 'runtime'", example = "none")
        @RequestParam(defaultValue = "none") errorType: String
    ): Mono<String> {
        return when (errorType) {
            "illegal" -> Mono.error<String>(IllegalArgumentException("Illegal argument"))
            "runtime" -> Mono.error<String>(RuntimeException("Runtime error"))
            else -> Mono.just("Success!")
        }.onErrorResume { exception ->
            when (exception) {
                is IllegalArgumentException -> {
                    Mono.just("Handled IllegalArgumentException: ${exception.message}")
                }
                is RuntimeException -> {
                    Mono.just("Handled RuntimeException: ${exception.message}")
                }
                else -> {
                    Mono.just("Handled unexpected error: ${exception.message}")
                }
            }
        }
    }

    @GetMapping("/retry")
    // TODO: Step 4.2.4 - retry - Retry on Failure
    // GET http://localhost:8080/api/lesson/monoFlux/errorHandling/retry?maxRetries=3
    @Operation(
        summary = "retry - Retry on failure",
        description = """Demonstrates retry for retrying operations on failure.
        |retry(n) - resubscribe to the source up to n times if it emits an error.
        |Useful for transient failures like network issues.
        |Note: This example will always fail after retries since we're using a constant error."""
    )
    fun retry(
        @Parameter(description = "Number of retry attempts", example = "3")
        @RequestParam(defaultValue = "3") maxRetries: Int
    ): Mono<String> {
        var attemptCount = 0
        return Mono.fromCallable {
                attemptCount++
                println("Attempt $attemptCount")
                if (attemptCount < maxRetries) {
                    throw RuntimeException("Transient error")
                }
                "Success after $attemptCount attempts!"
            }
            .retry(maxRetries.toLong())
    }

    @GetMapping("/timeout")
    // TODO: Step 4.2.5 - timeout - Prevent Hanging
    // GET http://localhost:8080/api/lesson/monoFlux/errorHandling/timeout?delayMs=5000&timeoutMs=1000
    @Operation(
        summary = "timeout - Fail if operation takes too long",
        description = """Demonstrates timeout for setting a maximum time limit.
        |timeout(duration) - if the source doesn't emit before the duration, emit an error.
        |Useful for preventing operations from hanging indefinitely."""
    )
    fun timeout(
        @Parameter(description = "Delay in milliseconds before emitting value", example = "100")
        @RequestParam(defaultValue = "100") delayMs: Long,
        @Parameter(description = "Timeout in milliseconds", example = "200")
        @RequestParam(defaultValue = "200") timeoutMs: Long
    ): Mono<String> {
        return Mono.just("Response after ${delayMs}ms")
            .delayElement(java.time.Duration.ofMillis(delayMs))
            .timeout(java.time.Duration.ofMillis(timeoutMs), Mono.just("Timeout fallback"))
    }
}
