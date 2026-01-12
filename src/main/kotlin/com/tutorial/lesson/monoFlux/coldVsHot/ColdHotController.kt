// TODO: Step 9 - Go to lesson.monoFlux.coldVsHot
// Tutorial: TUTORIAL_STEPS.md#step-9-go-to-lessmonofluxcoldvshot
package com.tutorial.lesson.monoFlux.coldVsHot

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lesson 5 - Cold vs Hot Publishers
 * Demonstrates the difference between cold and hot publishers in reactive streams.
 *
 * Key Concepts:
 * - Cold Publishers: Emit data from scratch for each subscriber (Mono, Flux.just, Flux.range)
 * - Hot Publishers: Emit data to all subscribers simultaneously (share, cache, replay)
 * - share(): Convert cold to hot, multicast to multiple subscribers
 * - cache(): Cache emissions for late subscribers
 * - replay(): Cache with buffer size limit
 */
@RestController
@RequestMapping("/api/lesson/monoFlux/coldHot")
@Tag(
    name = "Lesson 5 - Cold vs Hot Publishers",
    description = """Understanding cold vs hot publishers in reactive streams.
    |Cold: Each subscriber gets its own data sequence.
    |Hot: All subscribers share the same data sequence."""
)
class ColdHotController {

    // ========== Cold Publishers ==========
    // TODO: Step 9.3.1 - Cold Publisher
    // GET http://localhost:8080/api/lesson/monoFlux/coldHot/cold-publisher

    @GetMapping("/cold-publisher")
    @Operation(
        summary = "Cold publisher - Each subscriber gets new data",
        description = """Demonstrates cold publisher behavior with Mono.just.
        |Cold publishers emit data from scratch for EACH subscriber.
        |Mono.just is cold - it creates the value when subscribed.
        |Each subscriber sees the same source data, emitted fresh."""
    )
    fun coldPublisher(): Flux<Map<String, Any>> {
        val counter = AtomicInteger(0)
        val coldFlux = Flux.defer {
            val count = counter.incrementAndGet()
            println("[Cold] Creating flux instance #$count")
            Flux.just(
                mapOf("subscriber" to count, "value" to "A"),
                mapOf("subscriber" to count, "value" to "B"),
                mapOf("subscriber" to count, "value" to "C")
            )
        }

        // Simulate two subscribers
        return Flux.merge(
            coldFlux.map { it + ("source" to "subscriber-1") },
            coldFlux.delaySubscription(Duration.ofMillis(100)).map { it + ("source" to "subscriber-2") }
        )
    }

    @GetMapping("/cold-range")
    @Operation(
        summary = "Cold publisher with Flux.range",
        description = """Demonstrates that Flux.range is also a cold publisher.
        |Each subscriber gets the same sequence (1, 2, 3).
        |The source doesn't start emitting until subscribed."""
    )
    fun coldRange(): Flux<String> {
        val counter = AtomicInteger(0)
        val coldFlux = Flux.defer {
            val id = counter.incrementAndGet()
            println("[Cold Range] Creating sequence #$id")
            Flux.range(1, 3).map { "Subscriber-$id: Value-$it" }
        }

        // Multiple subscribers to the same cold publisher
        return Flux.merge(
            coldFlux,
            coldFlux.delaySubscription(Duration.ofMillis(50))
        )
    }

    // ========== Hot Publishers with share() ==========
    // TODO: Step 9.3.2 - Hot Publisher with share()
    // GET http://localhost:8080/api/lesson/monoFlux/coldHot/share-operator

    @GetMapping("/share-operator")
    @Operation(
        summary = "share() - Convert cold to hot",
        description = """Demonstrates share() operator to convert cold to hot publisher.
        |share() multicasts emissions to multiple subscribers.
        |Once a subscriber subscribes, the source starts emitting.
        |Late subscribers miss earlier emissions."""
    )
    fun shareOperator(): Flux<Map<String, String>> {
        val counter = AtomicInteger(0)
        val hotFlux = Flux.interval(Duration.ofMillis(100))
            .take(3)
            .doOnSubscribe { println("[Hot] Subscriber #${counter.incrementAndGet()}") }
            .map { tick -> mapOf("tick" to tick.toString(), "timestamp" to System.currentTimeMillis().toString()) }
            .share() // Convert cold to hot!

        // Simulate multiple subscribers
        return Flux.merge(
            hotFlux.map { it + ("subscriber" to "first") },
            hotFlux.delaySubscription(Duration.ofMillis(250)).map { it + ("subscriber" to "second") }
        )
    }

    @GetMapping("/share-with-ref-count")
    @Operation(
        summary = "share() with refCount behavior",
        description = """Demonstrates share() refCount - source starts on first subscribe, stops on last cancel.
        |share() uses refCount(1) by default.
        |Source connects when first subscriber arrives.
        |Source disconnects when last subscriber cancels."""
    )
    fun shareWithRefCount(): Flux<String> {
        val counter = AtomicInteger(0)
        return Flux.interval(Duration.ofMillis(50))
            .doOnSubscribe { println("Subscribe #${counter.incrementAndGet()}") }
            .doOnCancel { println("Cancel! Active: ${counter.get()}") }
            .take(5)
            .map { "Tick: $it, Active subs: ${counter.get()}" }
            .share()
    }

    // ========== cache() Operator ==========
    // TODO: Step 9.3.3 - Cache for Late Subscribers
    // GET http://localhost:8080/api/lesson/monoFlux/coldHot/cache-operator

    @GetMapping("/cache-operator")
    @Operation(
        summary = "cache() - Cache emissions for late subscribers",
        description = """Demonstrates cache() operator for caching emissions.
        |cache() stores all emissions and replays them to late subscribers.
        |Unlike share(), late subscribers get ALL cached values.
        |Useful for expensive computations that should run once."""
    )
    fun cacheOperator(): Flux<String> {
        val computationCount = AtomicInteger(0)
        val cachedFlux = Flux.defer {
            val count = computationCount.incrementAndGet()
            println("[Cache] Running expensive computation #$count")
            Flux.just("Result-1", "Result-2", "Result-3")
                .delayElements(Duration.ofMillis(100))
        }
            .cache() // Cache all emissions

        // First subscriber triggers computation
        val first = cachedFlux.map { "First subscriber: $it" }
        // Second subscriber gets cached values (computation doesn't run again)
        val second = cachedFlux.delaySubscription(Duration.ofMillis(400))
            .map { "Second subscriber (cached): $it" }

        return Flux.merge(first, second)
    }

    @GetMapping("/cache-with-ttl")
    @Operation(
        summary = "cache(Duration) - Cache with time-to-live",
        description = """Demonstrates cache with TTL (time-to-live).
        |cache(Duration) keeps values cached for the specified duration.
        |After TTL expires without subscribers, cache is cleared.
        |New subscriber after TTL triggers recomputation."""
    )
    fun cacheWithTtl(
        @Parameter(description = "First subscriber delay (ms)", example = "0")
        @RequestParam(defaultValue = "0") firstDelay: Long,
        @Parameter(description = "Second subscriber delay (ms)", example = "2000")
        @RequestParam(defaultValue = "2000") secondDelay: Long
    ): Flux<String> {
        val computeCount = AtomicInteger(0)

        val cachedFlux = Flux.defer {
            val id = computeCount.incrementAndGet()
            println("[Cache TTL] Computation #$id at ${System.currentTimeMillis()}")
            Flux.just("Value-1", "Value-2")
        }
            .cache(Duration.ofMillis(1500)) // Cache for 1.5 seconds

        val first = cachedFlux
            .delaySubscription(Duration.ofMillis(firstDelay))
            .map { "[First] Computation #${computeCount.get()}: $it" }

        val second = cachedFlux
            .delaySubscription(Duration.ofMillis(secondDelay))
            .map { "[Second] Computation #${computeCount.get()}: $it" }

        return Flux.merge(first, second)
    }

    // ========== replay() Operator ==========

    @GetMapping("/replay-operator")
    @Operation(
        summary = "replay() - Cache with buffer size limit",
        description = """Demonstrates replay() operator for caching with buffer limit.
        |replay(n) caches only the last n emissions.
        |Late subscribers get the last n values, not all values.
        |Memory-efficient alternative to cache() for long-running streams."""
    )
    fun replayOperator(): Flux<String> {
        val replayFlux = Flux.interval(Duration.ofMillis(100))
            .take(10)
            .map { "Event-$it" }
            .replay(3) // Cache only last 3 values
            .autoConnect() // Start on first subscription

        // First subscriber sees all events
        val first = replayFlux.map { "[First] $it" }
        // Second subscriber (after 500ms) only gets last 3 events
        val second = replayFlux
            .delaySubscription(Duration.ofMillis(500))
            .map { "[Second - only last 3] $it" }

        return Flux.merge(first, second)
    }

    // ========== Comparison: Cold vs Hot ==========

    @GetMapping("/comparison")
    @Operation(
        summary = "Direct comparison: Cold vs Hot",
        description = """Side-by-side comparison of cold vs hot publisher behavior.
        |Cold: Each subscriber gets its own independent sequence.
        |Hot: All subscribers share the same sequence.
        |Notice how the hot publisher's sequence is shared between subscribers."""
    )
    fun comparison(): Flux<Map<String, Any>> {
        val timestamp = System.currentTimeMillis()

        val coldFlux = Flux.defer {
            Flux.interval(Duration.ofMillis(100))
                .map { mapOf("type" to "cold", "tick" to it, "subscriber" to Thread.currentThread().name) }
                .take(3)
        }

        val hotFlux = Flux.interval(Duration.ofMillis(100))
            .map { mapOf("type" to "hot", "tick" to it, "time" to System.currentTimeMillis()) }
            .take(3)
            .share()

        val coldResult = coldFlux.map { it + ("label" to "cold-subscriber") }
        val hotResult = hotFlux.map { it + ("label" to "hot-subscriber-1") }
        val hotResult2 = hotFlux.delaySubscription(Duration.ofMillis(150)).map { it + ("label" to "hot-subscriber-2") }

        return Flux.merge(coldResult, hotResult, hotResult2)
    }

    // ========== AutoConnect vs RefCount ==========

    @GetMapping("/auto-connect")
    @Operation(
        summary = "autoConnect() - Start immediately or after n subscribers",
        description = """Demonstrates autoConnect() behavior.
        |autoConnect() starts source immediately (eager).
        |autoConnect(n) waits for n subscribers before starting.
        |Once connected, stays connected even if all subscribers cancel."""
    )
    fun autoConnect(
        @Parameter(description = "Number of subscribers before connecting", example = "2")
        @RequestParam(defaultValue = "2") minSubscribers: Int
    ): Flux<String> {
        return Flux.interval(Duration.ofMillis(100))
            .doOnSubscribe { println("New subscriber") }
            .take(5)
            .map { "Event: $it" }
            .publish()
            .autoConnect(minSubscribers)
    }

    @GetMapping("/connectable-manual")
    @Operation(
        summary = "ConnectableFlux - Manual connection control",
        description = """Demonstrates ConnectableFlux with manual connect().
        |publish() returns a ConnectableFlux that doesn't start until connect() is called.
        |Gives you explicit control over when the source starts.
        |Useful for coordinating multiple subscribers."""
    )
    fun connectableManual(): Flux<String> {
        val connectableFlux = Flux.interval(Duration.ofMillis(100))
            .take(3)
            .map { "Item: $it" }
            .publish()

        // Connect manually (in a real app, this would be triggered by an event)
        connectableFlux.connect()

        return connectableFlux
    }
}
