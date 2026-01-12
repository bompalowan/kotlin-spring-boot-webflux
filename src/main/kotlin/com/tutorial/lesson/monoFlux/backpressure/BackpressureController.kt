// TODO: Step 10 - Go to lesson.monoFlux.backpressure
// Tutorial: TUTORIAL_STEPS.md#step-10-go-to-lessmonofluxbackpressure
package com.tutorial.lesson.monoFlux.backpressure

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import java.time.Duration
import java.util.concurrent.atomic.AtomicLong

/**
 * Lesson 5 - Backpressure in Reactive Streams
 * Demonstrates backpressure strategies for handling fast producer / slow consumer scenarios.
 *
 * Key Concepts:
 * - Backpressure: Consumer controls how fast producer emits
 * - onBackpressureBuffer: Buffer excess items until consumer is ready
 * - onBackpressureDrop: Drop excess items (oldest first)
 * - onBackpressureLatest: Keep only the latest item
 * - rateLimit: Limit emission rate
 * - baseSubscriber: Fine-grained request control
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/backpressure")
@Tag(
    name = "Lesson 5 - Backpressure",
    description = """Backpressure strategies for handling fast producer / slow consumer scenarios.
    |Backpressure allows consumers to control the flow rate, preventing overwhelming the consumer.
    |Critical for preventing out-of-memory errors and maintaining system stability."""
)
class BackpressureController {

    // ========== onBackpressureBuffer ==========
    // TODO: Step 10.3.1 - Buffer Strategy
    // GET http://localhost:8080/api/lesson/monoFlux/backpressure/buffer?producerDelay=10&consumerDelay=100

    @GetMapping("/buffer")
    @Operation(
        summary = "onBackpressureBuffer - Buffer excess items",
        description = """Demonstrates onBackpressureBuffer strategy.
        |Excess items are buffered until the consumer is ready.
        |Default buffer size is small (32-128 items depending on implementation).
        |Warning: Can cause memory issues if buffer grows too large!"""
    )
    fun buffer(
        @Parameter(description = "Producer delay (ms)", example = "10")
        @RequestParam(defaultValue = "10") producerDelay: Long,
        @Parameter(description = "Consumer delay (ms)", example = "100")
        @RequestParam(defaultValue = "100") consumerDelay: Long
    ): Flux<Map<String, Any>> {
        val produced = AtomicLong(0)
        val consumed = AtomicLong(0)

        return Flux.interval(Duration.ofMillis(producerDelay))
            .doOnNext {
                println("[Producer] Emitting: $it (Total: ${produced.incrementAndGet()})")
            }
            .onBackpressureBuffer() // Buffer excess items
            .map { tick ->
                println("[Consumer] Processing: $tick (Total: ${consumed.incrementAndGet()})")
                Thread.sleep(consumerDelay)
                mapOf<String, Any>(
                    "tick" to tick,
                    "produced" to produced.get(),
                    "consumed" to consumed.get(),
                    "bufferSize" to (produced.get() - consumed.get())
                )
            }
            .take(10)
    }

    @GetMapping("/buffer-with-size")
    @Operation(
        summary = "onBackpressureBuffer with size limit",
        description = """Demonstrates onBackpressureBuffer with custom buffer size.
        |onBackpressureBuffer(size) limits how many items are buffered.
        |When buffer is full, strategy can be DROP_OLDEST, DROP_LATEST, or ERROR.
        |Prevents unbounded memory growth."""
    )
    fun bufferWithSize(
        @Parameter(description = "Buffer size", example = "5")
        @RequestParam(defaultValue = "5") bufferSize: Int
    ): Flux<String> {
        return Flux.interval(Duration.ofMillis(10))
            .onBackpressureBuffer(bufferSize) { dropped ->
                println("[Buffer] Dropped: $dropped (buffer full)")
            }
            .delayElements(Duration.ofMillis(100))
            .map { "Processed: $it" }
            .take(10)
    }

    // ========== onBackpressureDrop ==========

    @GetMapping("/drop")
    @Operation(
        summary = "onBackpressureDrop - Drop excess items",
        description = """Demonstrates onBackpressureDrop strategy.
        |When consumer can't keep up, excess items are dropped.
        |Only keeps up with the latest request amount from consumer.
        |Good for real-time data where old data is less valuable."""
    )
    fun drop(
        @Parameter(description = "Producer delay (ms)", example = "10")
        @RequestParam(defaultValue = "10") producerDelay: Long,
        @Parameter(description = "Consumer delay (ms)", example = "100")
        @RequestParam(defaultValue = "100") consumerDelay: Long
    ): Flux<Map<String, Any>> {
        val produced = AtomicLong(0)
        val consumed = AtomicLong(0)
        val dropped = AtomicLong(0)

        return Flux.interval(Duration.ofMillis(producerDelay))
            .doOnNext { produced.incrementAndGet() }
            .onBackpressureDrop { droppedValue ->
                dropped.incrementAndGet()
                println("[Drop] Dropped item: $droppedValue")
            }
            .map { tick ->
                consumed.incrementAndGet()
                Thread.sleep(consumerDelay)
                mapOf<String, Any>(
                    "tick" to tick,
                    "produced" to produced.get(),
                    "consumed" to consumed.get(),
                    "dropped" to dropped.get()
                )
            }
            .take(10)
    }

    // ========== onBackpressureLatest ==========

    @GetMapping("/latest")
    @Operation(
        summary = "onBackpressureLatest - Keep only latest item",
        description = """Demonstrates onBackpressureLatest strategy.
        |When consumer can't keep up, only the latest item is kept.
        |Intermediate items are dropped, but latest is always available.
        |Useful for state updates where only current state matters."""
    )
    fun latest(
        @Parameter(description = "Producer delay (ms)", example = "10")
        @RequestParam(defaultValue = "10") producerDelay: Long,
        @Parameter(description = "Consumer delay (ms)", example = "100")
        @RequestParam(defaultValue = "100") consumerDelay: Long
    ): Flux<Map<String, Any>> {
        val produced = AtomicLong(0)
        val processed = AtomicLong(0)

        return Flux.interval(Duration.ofMillis(producerDelay))
            .doOnNext { produced.incrementAndGet() }
            .onBackpressureLatest()
            .map { tick ->
                processed.incrementAndGet()
                Thread.sleep(consumerDelay)
                mapOf<String, Any>(
                    "latestTick" to tick,
                    "totalProduced" to produced.get(),
                    "totalProcessed" to processed.get(),
                    "skipped" to (produced.get() - processed.get())
                )
            }
            .take(10)
    }

    // ========== rateLimit ==========

    @GetMapping("/rate-limit")
    @Operation(
        summary = "rateLimit - Limit emission rate (using delayElements)",
        description = """Demonstrates rate limiting using delayElements as an alternative.
        |delayElements adds a delay between each element, effectively limiting the rate.
        |This provides similar behavior to rateLimit in other libraries."""
    )
    fun rateLimit(
        @Parameter(description = "Max elements per period", example = "2")
        @RequestParam(defaultValue = "2") elements: Int,
        @Parameter(description = "Period in milliseconds", example = "1000")
        @RequestParam(defaultValue = "1000") periodMs: Long
    ): Flux<Map<String, Any>> {
        val delayPerElement = (periodMs.toDouble() / elements).toLong().coerceAtLeast(1)
        return Flux.interval(Duration.ofMillis(10))
            .delayElements(Duration.ofMillis(delayPerElement))
            .map { tick ->
                mapOf(
                    "tick" to tick,
                    "delayPerElement" to delayPerElement,
                    "timestamp" to System.currentTimeMillis()
                )
            }
            .take(elements.toLong())
    }

    // ========== Sample (Throttling) ==========

    @GetMapping("/sample")
    @Operation(
        summary = "sample - Throttle emissions",
        description = """Demonstrates sample operator for throttling.
        |sample(period) emits only the last item seen during each period.
        |Like taking snapshots at regular intervals.
        |Useful for reducing data volume from fast-moving streams."""
    )
    fun sample(
        @Parameter(description = "Sample period (ms)", example = "500")
        @RequestParam(defaultValue = "500") periodMs: Long
    ): Flux<String> {
        return Flux.interval(Duration.ofMillis(50))
            .sample(Duration.ofMillis(periodMs))
            .map { "Sampled: $it" }
            .take(10)
            .doOnNext { println("[Sample] $it at ${System.currentTimeMillis()}") }
    }

    // ========== Throttle First ==========

    @GetMapping("/throttle-first")
    @Operation(
        summary = "Throttle First - Using sample (alternative)",
        description = """Demonstrates throttling using sample operator.
        |sample(duration) emits the last item seen during each period.
        |This provides similar behavior to throttleFirst in other libraries."""
    )
    fun throttleFirst(
        @Parameter(description = "Throttle duration (ms)", example = "500")
        @RequestParam(defaultValue = "500") durationMs: Long
    ): Flux<String> {
        return Flux.interval(Duration.ofMillis(50))
            .sample(Duration.ofMillis(durationMs))
            .map { "Throttled: $it" }
            .take(10)
            .doOnNext { println("[ThrottleFirst] $it at ${System.currentTimeMillis()}") }
    }

    // ========== Comparison of Strategies ==========

    @GetMapping("/comparison")
    @Operation(
        summary = "Compare all backpressure strategies",
        description = """Side-by-side comparison of different backpressure strategies.
        |Each strategy handles excess items differently.
        |Choose based on your use case: buffer (keep all), drop (skip old), latest (keep current)."""
    )
    fun comparison(): Flux<Map<String, Any>> {
        val fastProducer = Flux.interval(Duration.ofMillis(10)).take(20)

        val buffered = fastProducer
            .onBackpressureBuffer()
            .delayElements(Duration.ofMillis(100))
            .map { mapOf("strategy" to "buffer", "value" to it) }

        val dropped = fastProducer
            .onBackpressureDrop()
            .delayElements(Duration.ofMillis(100))
            .map { mapOf("strategy" to "drop", "value" to it) }

        val latest = fastProducer
            .onBackpressureLatest()
            .delayElements(Duration.ofMillis(100))
            .map { mapOf("strategy" to "latest", "value" to it) }

        return Flux.merge(
            buffered.take(5),
            dropped.take(5),
            latest.take(5)
        )
    }

    // ========== Practical Use Case: API Throttling ==========

    @GetMapping("/practical-api-throttling")
    @Operation(
        summary = "Practical: API call throttling",
        description = """Real-world example: Throttling API calls to respect rate limits.
        |Many external APIs have rate limits (e.g., 100 requests per minute).
        |Use delayElements to ensure you don't exceed these limits.
        |This prevents HTTP 429 (Too Many Requests) errors."""
    )
    fun practicalApiThrottling(): Flux<Map<String, Any>> {
        // Simulate fast stream of data that needs API enrichment
        return Flux.interval(Duration.ofMillis(10))
            .take(10)
            .delayElements(Duration.ofMillis(500)) // Max 2 API calls per second
            .map { id ->
                // Simulate API call
                mapOf<String, Any>(
                    "userId" to id,
                    "timestamp" to System.currentTimeMillis(),
                    "status" to "fetched"
                )
            }
            .doOnNext { println("[API] Fetched user ${it["userId"]}") }
    }

    // ========== Practical Use Case: UI Updates ==========

    @GetMapping("/practical-ui-updates")
    @Operation(
        summary = "Practical: UI update throttling",
        description = """Real-world example: Throttling UI updates from fast data stream.
        |When data arrives faster than UI can render (e.g., stock prices, sensor data).
        |Use sample to update UI at reasonable intervals without overwhelming the browser.
        |This prevents UI lag and improves user experience."""
    )
    fun practicalUiUpdates(): Flux<Map<String, Any>> {
        // Simulate real-time stock price updates (arriving every 50ms)
        return Flux.interval(Duration.ofMillis(50))
            .take(20)
            .map { tick ->
                mapOf(
                    "symbol" to "STOCK",
                    "price" to (100 + Math.random() * 10).toInt(),
                    "tick" to tick
                )
            }
            .sample(Duration.ofMillis(500)) // Update UI every 500ms
            .map { data ->
                val symbol = data["symbol"]
                val price = data["price"]
                println("[UI] Update: $symbol = $$price")
                data + ("updateType" to "throttled")
            }
    }
}
