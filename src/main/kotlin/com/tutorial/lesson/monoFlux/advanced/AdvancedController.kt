package com.tutorial.lesson.monoFlux.advanced

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Duration

/**
 * Lesson 5 - Advanced Reactive Patterns
 * Demonstrates composition, timing, and combination operators.
 *
 * Key Concepts:
 * - Composition: Combining multiple reactive streams
 * - Timing: Delaying, sampling, and time-based operations
 * - zip: Combining streams element-by-element (wait for all)
 * - merge: Concatenating streams (emit as they come)
 * - concat: Emit streams sequentially (one after another)
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/advanced")
@Tag(
    name = "Lesson 5 - Advanced Patterns",
    description = """Advanced reactive patterns for stream composition and timing.
    |Composition operators allow you to combine multiple streams in different ways."""
)
class AdvancedController {

    // ========== Timing Operators ==========

    @GetMapping("/delayed")
    @Operation(
        summary = "delayElement - Delay emission",
        description = """Returns a response after specified delay using delayElement.
        |delayElement(duration) - shifts the emission of the item downstream by the specified duration.
        |The subscription happens immediately, but the value is emitted after the delay."""
    )
    fun delayed(
        @Parameter(description = "Delay in milliseconds", example = "1000")
        @RequestParam(defaultValue = "1000") delayMs: Long
    ): Mono<String> {
        return Mono.just("Response after ${delayMs}ms delay")
            .delayElement(Duration.ofMillis(delayMs))
    }

    @GetMapping("/interval")
    @Operation(
        summary = "Flux.interval - Periodic emission",
        description = """Emits incrementing numbers at regular intervals using Flux.interval.
        |interval(period) - creates a Flux that emits 0, 1, 2... at the specified period.
        |Useful for polling, heartbeats, or periodic tasks.
        |This example emits 5 values every 500ms."""
    )
    fun interval(
        @Parameter(description = "Interval in milliseconds", example = "500")
        @RequestParam(defaultValue = "500") intervalMs: Long
    ): Flux<Long> {
        return Flux.interval(Duration.ofMillis(intervalMs))
            .take(5) // Limit to 5 emissions
            .doOnNext { println("Emitted: $it") }
    }

    @GetMapping("/delay-sequence")
    @Operation(
        summary = "delayElements - Delay each element",
        description = """Delays each element in a Flux by a specified duration.
        |delayElements(duration) - shifts the emission of all elements downstream by the duration.
        |Each element is delayed relative to the previous one."""
    )
    fun delaySequence(
        @Parameter(description = "Delay between elements in milliseconds", example = "200")
        @RequestParam(defaultValue = "200") delayMs: Long
    ): Flux<String> {
        return Flux.just("A", "B", "C", "D", "E")
            .delayElements(Duration.ofMillis(delayMs))
    }

    // ========== Composition Operators ==========

    @GetMapping("/combine-zip")
    @Operation(
        summary = "zip - Combine element-by-element",
        description = """Demonstrates zip for combining multiple publishers element-by-element.
        |zip(flux1, flux2) - waits for all sources to emit, then combines them into a tuple.
        |Emits only when ALL sources have emitted. Slowest source determines pace.
        |This is useful when you need data from multiple sources simultaneously."""
    )
    fun combineZip(): Flux<String> {
        val flux1 = Flux.just("A", "B", "C")
        val flux2 = Flux.just("1", "2", "3")
        // Combines: (A,1), (B,2), (C,3)
        return Flux.zip(flux1, flux2).map { "${it.t1}${it.t2}" }
        // Result: "A1", "B2", "C3"
    }

    @GetMapping("/combine-zip-with")
    @Operation(
        summary = "zipWith - Combine with another publisher",
        description = """Demonstrates zipWith for combining with a single other publisher.
        |zipWith(other) - operator version of zip, combines two publishers element-by-element.
        |More concise than Flux.zip when combining just two sources."""
    )
    fun combineZipWith(): Flux<String> {
        return Flux.just("Apple", "Banana", "Cherry")
            .zipWith(Flux.just("Red", "Yellow", "Red"))
            .map { "${it.t1} is ${it.t2}" }
    }

    @GetMapping("/combine-merge")
    @Operation(
        summary = "merge - Interleave emissions",
        description = """Demonstrates merge for interleaving emissions from multiple sources.
        |merge(flux1, flux2) - subscribes to all sources and emits values as they come.
        |Values are interleaved based on when they're emitted (not waiting for alignment).
        |Order is not guaranteed between sources."""
    )
    fun combineMerge(): Flux<String> {
        val flux1 = Flux.just("A1", "A2", "A3")
            .delayElements(Duration.ofMillis(100))
        val flux2 = Flux.just("B1", "B2", "B3")
            .delayElements(Duration.ofMillis(150))

        return flux1.mergeWith(flux2)
    }

    @GetMapping("/combine-concat")
    @Operation(
        summary = "concat - Sequential emissions",
        description = """Demonstrates concat for sequential emission of multiple sources.
        |concat(flux1, flux2) - emits all elements from flux1, then all from flux2.
        |Maintains ordering within and between sources.
        |Unlike merge, this waits for the first source to complete before starting the second."""
    )
    fun combineConcat(): Flux<String> {
        val flux1 = Flux.just("A1", "A2", "A3")
        val flux2 = Flux.just("B1", "B2", "B3")

        return flux1.concatWith(flux2)
    }

    @GetMapping("/combine-start-with")
    @Operation(
        summary = "startWith - Prefix with values",
        description = """Demonstrates startWith for prepending values to a Flux.
        |startWith(values) - emits the given values first, then emissions from the source.
        |Useful for adding headers, defaults, or initial values to a stream."""
    )
    fun combineStartWith(): Flux<String> {
        return Flux.just("B", "C", "D")
            .startWith("A")
    }

    // ========== Collection Operators ==========

    @GetMapping("/collect-list")
    @Operation(
        summary = "collectList - Gather all elements into a List",
        description = """Collects all elements from a Flux into a Mono<List>.
        |collectList() - buffers all elements until the source completes, then emits the list.
        |Be careful with infinite or very large streams - this buffers everything in memory."""
    )
    fun collectList(): Mono<List<Int>> {
        return Flux.range(1, 10).collectList()
    }

    @GetMapping("/collect-map")
    @Operation(
        summary = "collectMap - Gather elements into a Map",
        description = """Collects elements from a Flux into a Mono<Map>.
        |collectMap { keySelector } - creates a Map using the provided key selector.
        |Useful for grouping or indexing data by a unique key."""
    )
    fun collectMap(): Mono<Map<String, Int>> {
        return Flux.just(
            "apple" to 1,
            "banana" to 2,
            "cherry" to 3
        )
            .map { it.first to it.second }
            .collectMap(
                { it.first },   // Key selector: use the fruit name
                { it.second }   // Value selector: use the number
            )
    }

    // ========== Taking and Skipping ==========

    @GetMapping("/operators-take")
    @Operation(
        summary = "take - Limit emissions",
        description = """Demonstrates take for limiting the number of emissions.
        |take(n) - emits only the first n elements, then completes.
        |Cancellation occurs automatically after n elements, preventing unnecessary work."""
    )
    fun operatorsTake(): Flux<Int> {
        return Flux.range(1, 100).take(5)  // Only emit 1, 2, 3, 4, 5
    }

    @GetMapping("/operators-skip")
    @Operation(
        summary = "skip - Ignore initial emissions",
        description = """Demonstrates skip for ignoring the first n elements.
        |skip(n) - drops the first n elements, then emits the rest.
        |Useful for pagination or skipping headers/initialization data."""
    )
    fun operatorsSkip(): Flux<Int> {
        return Flux.range(1, 10).skip(5)  // Skip 1-5, emit 6-10
    }

    @GetMapping("/operators-take-last")
    @Operation(
        summary = "takeLast - Take final emissions",
        description = """Demonstrates takeLast for taking the last n elements.
        |takeLast(n) - buffers the last n elements and emits them when source completes.
        |Must buffer elements, so be careful with large n values."""
    )
    fun operatorsTakeLast(): Flux<Int> {
        return Flux.range(1, 10).takeLast(3)  // Emit only 8, 9, 10
    }
}
