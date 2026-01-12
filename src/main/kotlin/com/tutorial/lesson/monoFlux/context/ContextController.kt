// TODO: Step 7 - Go to lesson.monoFlux.context
// Tutorial: TUTORIAL_STEPS.md#step-7-go-to-lessmonofluxcontext
package com.tutorial.lesson.monoFlux.context

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Mono
import reactor.util.context.Context

/**
 * Lesson 5 - Context in Reactive Streams
 * Demonstrates the use of Reactor Context for propagating data through a reactive pipeline.
 *
 * Key Concepts:
 * - Context is an immutable key-value store that flows with the reactive stream
 * - Unlike thread-local, context is bound to the subscription, not the thread
 * - contextWrite(): Writes data to the context for downstream operators
 * - deferContextual(): Reads from the context lazily when subscribed
 * - Useful for: request tracing, user authentication, transaction IDs, etc.
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/context")
@Tag(
    name = "Lesson 5 - Context",
    description = "Reactor Context for propagating data through reactive pipelines. Context flows with your stream, independent of threads. Essential for request-scoped data like tracing, auth, and configuration."
)
class ContextController {

    companion object {
        private const val REQUEST_ID_KEY = "requestId"
        private const val USER_KEY = "user"
        private const val CORRELATION_ID_KEY = "correlationId"
    }

    // ========== Basic Context Operations ==========
    // TODO: Step 7.3.1 - Write and Read Context
    // GET http://localhost:8080/api/lesson/monoFlux/context/write-and-read?requestId=req-12345

    @GetMapping("/write-and-read")
    @Operation(
        summary = "Write and read from context",
        description = "Demonstrates writing to and reading from the Reactor context. contextWrite() adds data to the context that flows downstream. deferContextual() lazily reads from the context when subscribed. The context is immutable - each write creates a new context."
    )
    fun writeAndRead(
        @Parameter(description = "Request ID to store in context", example = "req-12345")
        @RequestParam(defaultValue = "req-12345") requestId: String
    ): Mono<String> {
        return Mono.deferContextual { context ->
            val id = context.getOrDefault(REQUEST_ID_KEY, "no-id")
            Mono.just("Request ID from context: $id")
        }
            .contextWrite { ctx -> ctx.put(REQUEST_ID_KEY, requestId) }
    }

    @GetMapping("/multiple-values")
    @Operation(
        summary = "Store multiple values in context",
        description = "Demonstrates storing multiple values in the context. contextWrite can be chained to add multiple values. Each contextWrite creates a new immutable context with additional values."
    )
    fun multipleValues(
        @Parameter(description = "Correlation ID", example = "corr-abc")
        @RequestParam(defaultValue = "corr-abc") correlationId: String
    ): Mono<Map<String, String>> {
        return Mono.deferContextual { context ->
            val requestId = context.getOrDefault(REQUEST_ID_KEY, "no-id") as String
            val user = context.getOrDefault(USER_KEY, "anonymous") as String
            val corrId = context.getOrDefault(CORRELATION_ID_KEY, "no-corr-id") as String
            Mono.just(mapOf(
                "requestId" to requestId,
                "user" to user,
                "correlationId" to corrId
            ))
        }
            .contextWrite { ctx -> ctx.put(REQUEST_ID_KEY, "req-" + System.currentTimeMillis()) }
            .contextWrite { ctx -> ctx.put(USER_KEY, "john.doe") }
            .contextWrite { ctx -> ctx.put(CORRELATION_ID_KEY, correlationId) }
    }

    // ========== Context in Pipeline ==========

    @GetMapping("/pipeline-propagation")
    @Operation(
        summary = "Context propagation through pipeline",
        description = "Demonstrates how context flows through a reactive pipeline. Once written to context, data is available to all downstream operators. Context is available even across thread switches (subscribeOn/publishOn)."
    )
    fun pipelinePropagation(
        @Parameter(description = "User ID to propagate", example = "user-123")
        @RequestParam(defaultValue = "user-123") userId: String
    ): Mono<String> {
        return Mono.deferContextual { context ->
            val user = context.getOrDefault(USER_KEY, "unknown")
            Mono.just("Processing for user: $user")
        }
            .map { msg -> "$msg - Step 1 complete" }
            .flatMap { msg -> Mono.just("$msg - Step 2 complete") }
            .map { msg -> "$msg - Step 3 complete" }
            .contextWrite { ctx -> ctx.put(USER_KEY, userId) }
    }

    @GetMapping("/nested-context")
    @Operation(
        summary = "Nested context writes",
        description = "Demonstrates nested context writes and scope. Inner contextWrite can override values from outer writes. The innermost contextWrite wins when values are duplicated."
    )
    fun nestedContext(
        @Parameter(description = "Outer value", example = "outer")
        @RequestParam(defaultValue = "outer") outerValue: String,
        @Parameter(description = "Inner value (overrides outer)", example = "inner")
        @RequestParam(defaultValue = "inner") innerValue: String
    ): Mono<String> {
        return Mono.deferContextual { context ->
            val value = context.getOrDefault("key", "none")
            Mono.just("Context value: $value")
        }
            .contextWrite { ctx ->
                // Inner write - this will override
                ctx.put("key", innerValue)
            }
            .contextWrite { ctx ->
                // Outer write - this will be overridden
                ctx.put("key", outerValue)
            }
    }

    // ========== Real-World Use Cases ==========
    // TODO: Step 7.3.4 - Real-World - Request Tracing
    // GET http://localhost:8080/api/lesson/monoFlux/context/request-tracing

    @GetMapping("/request-tracing")
    @Operation(
        summary = "Request tracing with context",
        description = "Real-world example: Using context for distributed tracing. A unique trace ID is added to context and flows through the entire request. Useful for logging, debugging, and tracking requests across services."
    )
    fun requestTracing(): Mono<Map<String, String>> {
        val traceId = "trace-${System.currentTimeMillis()}"
        val spanId = "span-${System.currentTimeMillis()}"

        return Mono.deferContextual { context ->
            val ctxTraceId = context.getOrDefault("traceId", "no-trace") as String
            val ctxSpanId = context.getOrDefault("spanId", "no-span") as String

            Mono.just(mapOf(
                "traceId" to ctxTraceId,
                "spanId" to ctxSpanId,
                "message" to "Request traced successfully"
            ))
        }
            .doOnNext { println("Processing request with trace ID: $traceId") }
            .map { data -> data + ("step" to "service-A") }
            .flatMap { data -> Mono.just(data + ("step" to "service-B")) }
            .contextWrite { ctx -> ctx.put("traceId", traceId) }
            .contextWrite { ctx -> ctx.put("spanId", spanId) }
    }

    @GetMapping("/user-context")
    @Operation(
        summary = "User authentication context",
        description = "Real-world example: Storing user authentication in context. User info is extracted (e.g., from JWT) and stored in context. All downstream operations can access user info without explicit passing."
    )
    fun userContext(
        @Parameter(description = "Username", example = "admin")
        @RequestParam(defaultValue = "admin") username: String,
        @Parameter(description = "Role", example = "ADMIN")
        @RequestParam(defaultValue = "ADMIN") role: String
    ): Mono<Map<String, Any>> {
        return Mono.deferContextual { context ->
            val user = context.getOrDefault<UserInfo>("userInfo", UserInfo("anonymous", "GUEST"))!!
            val isAuthenticated = context.getOrDefault("authenticated", false) as Boolean

            Mono.just(mapOf<String, Any>(
                "username" to user.username,
                "role" to user.role,
                "authenticated" to isAuthenticated,
                "canAccess" to (user.role == "ADMIN")
            ))
        }
            .contextWrite { ctx ->
                ctx.put("userInfo", UserInfo(username, role))
                    .put("authenticated", true)
            }
    }

    @GetMapping("/context-or-default")
    @Operation(
        summary = "Context value with fallback",
        description = "Demonstrates reading from context with a default fallback. Use getOrDefault() when a value might not exist in context. This prevents exceptions when expected context values are missing."
    )
    fun contextOrDefault(
        @Parameter(description = "Whether to include the value in context", example = "true")
        @RequestParam(defaultValue = "true") includeValue: Boolean
    ): Mono<String> {
        val writeOp = if (includeValue) {
            { ctx: Context -> ctx.put("optionalKey", "value-present") }
        } else {
            { ctx: Context -> ctx } // No write
        }

        return Mono.deferContextual { context ->
            val value = context.getOrDefault("optionalKey", "default-value")
            Mono.just("Retrieved: $value (used ${if (includeValue) "context" else "default"})")
        }
            .contextWrite(writeOp)
    }

    // ========== Data Classes ==========

    private data class UserInfo(
        val username: String,
        val role: String
    )
}
