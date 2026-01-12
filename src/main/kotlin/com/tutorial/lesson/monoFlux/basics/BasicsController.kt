// TODO: Step 2 - Go to lesson.monoFlux.basics
// Tutorial: https://github.com/your-repo/blob/main/TUTORIAL_STEPS.md#step-2-go-to-lessmonofluxbasics
package com.tutorial.lesson.monoFlux.basics

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * Lesson 5 - Mono/Flux Basics
 * Demonstrates the fundamental building blocks of reactive programming in Project Reactor.
 *
 * Key Concepts:
 * - Mono: A reactive stream that emits 0 or 1 items
 * - Flux: A reactive stream that emits 0 to N items
 * - Operators: Functions that transform and compose reactive streams
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/basics")
@Tag(
    name = "Lesson 5 - Mono/Flux Basics",
    description = """Fundamental reactive programming concepts with Mono and Flux.
    |Mono represents 0-1 results (like Optional but async).
    |Flux represents 0-N results (like Stream but async).
    |Both are lazy and don't execute until subscribed."""
)
class BasicsController {

    // ========== Mono Examples ==========
    // TODO: Step 2.2.1 - Your First Mono
    // GET http://localhost:8080/api/lesson/monoFlux/basics/hello

    @GetMapping("/hello")
    @Operation(
        summary = "Simple Hello World with Mono",
        description = """Returns a basic hello message using Mono.just().
        |Mono.just() creates a Mono that emits the given value when subscribed.
        |This is the simplest way to wrap a value in a reactive type."""
    )
    fun hello(): Mono<String> {
        return Mono.just("Hello from Mono/Flux Basics!")
    }

    @GetMapping("/greet/{name}")
    @Operation(
        summary = "Personalized Greeting",
        description = """Returns a personalized greeting with the provided name.
        |Demonstrates path variable handling in reactive endpoints.
        |The result is computed synchronously but returned as a Mono for consistency."""
    )
    fun greet(
        @Parameter(description = "Name of the person to greet", example = "John")
        @PathVariable name: String
    ): Mono<String> {
        return Mono.just("Hello, $name! Welcome to reactive programming.")
    }

    @GetMapping("/empty")
    @Operation(
        summary = "Empty Mono",
        description = """Returns an empty Mono that completes without emitting any value.
        |Mono.empty() is useful when you have no value to return but want to maintain the reactive type.
        |Equivalent to Optional.empty() but for reactive streams."""
    )
    fun empty(): Mono<String> {
        return Mono.empty()
    }

    @GetMapping("/error")
    @Operation(
        summary = "Error Mono",
        description = """Returns a Mono that immediately emits an error.
        |Mono.error() creates a Mono that terminates with the specified exception.
        |Useful for error propagation in reactive pipelines."""
    )
    fun error(): Mono<String> {
        return Mono.error(RuntimeException("This is a deliberate error for demonstration"))
    }

    // ========== Flux Examples ==========
    // TODO: Step 2.2.2 - Your First Flux
    // GET http://localhost:8080/api/lesson/monoFlux/basics/numbers?count=10

    @GetMapping("/numbers")
    @Operation(
        summary = "Stream of numbers",
        description = """Returns numbers from 1 to specified count using Flux.range().
        |Flux.range(start, count) creates a Flux that emits a sequence of integers.
        |Values are emitted lazily as the consumer requests them."""
    )
    fun getNumbers(
        @Parameter(description = "Number of items to emit", example = "10")
        @RequestParam(defaultValue = "10") count: Int
    ): Flux<Int> {
        return Flux.range(1, count)
    }

    @GetMapping("/fruits")
    @Operation(
        summary = "List of fruits",
        description = """Returns a stream of fruit names using Flux.just().
        |Flux.just() creates a Flux that emits the given values.
        |All values are known upfront, similar to Arrays.asList() but reactive."""
    )
    fun getFruits(): Flux<String> {
        return Flux.just("Apple", "Banana", "Orange", "Mango", "Grapes")
    }

    @GetMapping("/from-list")
    @Operation(
        summary = "Flux from Iterable",
        description = """Creates a Flux from an existing collection using Flux.fromIterable().
        |Useful when you have an existing collection and want to make it reactive.
        |Items are emitted one at a time, not all at once."""
    )
    fun fromList(): Flux<String> {
        val items = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5")
        return Flux.fromIterable(items)
    }

    // ========== Transformation Examples ==========
    // TODO: Step 2.2.3 - Transformation with map
    // POST http://localhost:8080/api/lesson/monoFlux/basics/uppercase

    @PostMapping("/uppercase")
    @Operation(
        summary = "Convert text to uppercase",
        description = """Transforms input text to uppercase using map operator.
        |map() applies a function to each item emitted by the Mono/Flux.
        |This is a synchronous transformation (doesn't switch threads)."""
    )
    fun uppercase(@RequestBody text: String): Mono<String> {
        return Mono.just(text).map { it.uppercase() }
    }

    @GetMapping("/numbers-doubled")
    @Operation(
        summary = "Double each number",
        description = """Returns a stream where each number is doubled.
        |Demonstrates map() operator on Flux to transform each element.
        |Each number from 1-5 is multiplied by 2 before emission."""
    )
    fun numbersDoubled(): Flux<Int> {
        return Flux.range(1, 5).map { it * 2 }
    }

    @GetMapping("/fruits-filtered")
    // TODO: Step 2.2.5 - Filtering
    // GET http://localhost:8080/api/lesson/monoFlux/basics/fruits-filtered
    @Operation(
        summary = "Filter items",
        description = """Returns only fruits that start with 'A' or 'B'.
        |filter() operator only emits items that match the predicate.
        |Items that don't match are simply dropped from the stream."""
    )
    fun fruitsFiltered(): Flux<String> {
        return Flux.just("Apple", "Banana", "Orange", "Mango", "Apricot")
            .filter { it.startsWith("A") || it.startsWith("B") }
    }

    // ========== Async Transformation Examples ==========
    // TODO: Step 2.2.4 - Async with flatMap
    // GET http://localhost:8080/api/lesson/monoFlux/basics/flatmap

    @GetMapping("/flatmap")
    @Operation(
        summary = "Async transformation with flatMap",
        description = """Demonstrates flatMap for async operations.
        |flatMap() is used when each item triggers another async operation.
        |Unlike map(), flatMap() returns a Mono/Flux instead of a direct value."""
    )
    fun flatMap(): Flux<Map<String, Any>> {
        // Simulate fetching users, then fetching their orders
        val users = Flux.just(
            mapOf("id" to 1, "name" to "Alice"),
            mapOf("id" to 2, "name" to "Bob"),
            mapOf("id" to 3, "name" to "Charlie")
        )

        return users.flatMap { user ->
            // Simulate async fetch of orders for each user
            val orders = Flux.just(
                mapOf("orderId" to "O${user["id"]}-1", "userId" to user["id"], "amount" to 100.0),
                mapOf("orderId" to "O${user["id"]}-2", "userId" to user["id"], "amount" to 200.0)
            )
            orders.map { order ->
                mapOf(
                    "user" to user,
                    "order" to order
                )
            }
        }
    }

    // ========== Combining Examples ==========
    // TODO: Step 2.2.6 - Combining with zip
    // GET http://localhost:8080/api/lesson/monoFlux/basics/zip

    @GetMapping("/zip")
    @Operation(
        summary = "Combine streams with zip",
        description = """Demonstrates zip() to combine multiple streams.
        |zip() waits for all streams to emit, then combines their values.
        |Useful when you need to gather data from multiple sources."""
    )
    fun zip(): Flux<Map<String, Any>> {
        val names = Flux.just("Alice", "Bob", "Charlie")
        val ages = Flux.just(25, 30, 35)
        val cities = Flux.just("NYC", "London", "Tokyo")

        return Flux.zip(names, ages, cities)
            .map { tuple ->
                mapOf(
                    "name" to tuple.t1,
                    "age" to tuple.t2,
                    "city" to tuple.t3
                )
            }
    }
}
