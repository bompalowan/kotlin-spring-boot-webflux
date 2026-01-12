# Kotlin WebFlux Tutorial - Step-by-Step Learning Guide

## Prerequisites

Before starting, ensure you have:
- Java 21+ installed
- Docker installed and running

---

## Step 1: Project Setup

### 1.1 Start the Application

```bash
# Navigate to project directory
cd /Users/7p100027/onboarding/reactiveweb2

# Start Docker services (Kafka, Zookeeper, Smocker)
docker-compose up -d kafka zookeeper smocker

# Verify services are running
docker ps

# Start the Spring Boot application
./gradlew bootRun
```

### 1.2 Access Swagger UI

Open your browser and go to:
```
http://localhost:8080/swagger-ui.html
```

You should see all the lesson APIs organized by tags.

---

## Step 2: Go to `lesson.monoFlux.basics`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/basics/`

**File to Open:** `BasicsController.kt`

### 2.1 What You Will Learn

In this package, you'll learn the **fundamental building blocks** of reactive programming:
- **Mono** - Represents 0 or 1 result (like `Optional` but async)
- **Flux** - Represents 0 to N results (like a stream)
- Basic operators: `map`, `flatMap`, `filter`, `zip`

### 2.2 Try These Endpoints (In Order)

#### Step 2.2.1: Your First Mono

```bash
curl http://localhost:8080/api/lesson/monoFlux/basics/hello
```

**What happens:**
- Returns "Hello, WebFlux!" wrapped in a Mono
- Think of Mono as a "promise" of a future value

**Key Concept:** `Mono<String>` = "I will give you a String eventually"

#### Step 2.2.2: Your First Flux

```bash
curl http://localhost:8080/api/lesson/monoFlux/basics/numbers?count=10
```

**What happens:**
- Returns numbers 1 through 10
- They arrive as multiple values over time

**Key Concept:** `Flux<Int>` = "I will give you many Ints over time"

#### Step 2.2.3: Transformation with map

```bash
curl -X POST http://localhost:8080/api/lesson/monoFlux/basics/uppercase \
  -H "Content-Type: application/json" \
  -d '"hello world"'
```

**What happens:**
- Takes "hello world"
- Transforms to uppercase
- Returns "HELLO WORLD"

**Key Concept:** `map` transforms each item synchronously

#### Step 2.2.4: Async with flatMap

```bash
curl http://localhost:8080/api/lesson/monoFlux/basics/flatmap
```

**What happens:**
- Fetches 3 users
- For each user, fetches their orders (async)
- Combines all orders into a single stream

**Key Concept:** `flatMap` is for when each item triggers another async operation

**Important:** `map` vs `flatMap`
- `map` = 1 input → 1 output (synchronous)
- `flatMap` = 1 input → 1 Mono/Flux output (asynchronous)

#### Step 2.2.5: Filtering

```bash
curl http://localhost:8080/api/lesson/monoFlux/basics/fruits-filtered
```

**What happens:**
- Fruits are emitted
- Only fruits starting with "A" or "B" pass through
- Returns filtered list

**Key Concept:** `filter` lets only items matching a condition through

#### Step 2.2.6: Combining with zip

```bash
curl http://localhost:8080/api/lesson/monoFlux/basics/zip
```

**What happens:**
- Combines two streams
- Waits for both to emit, then pairs them
- Returns combined results

**Key Concept:** `zip` = wait for multiple streams, combine their results

### 2.3 Code to Study

Open `BasicsController.kt` and read these sections:

```kotlin
// Line ~40: Simple Mono
fun hello(): Mono<String> {
    return Mono.just("Hello, WebFlux!")
}
```

**Note:** `Mono.just()` creates a Mono that immediately emits the value

```kotlin
// Line ~55: Simple Flux
fun numbers(): Flux<Int> {
    return Flux.range(1, 5)
}
```

**Note:** `Flux.range()` creates a Flux that emits a range of numbers

```kotlin
// Line ~70: Map operator
fun uppercase(): Flux<String> {
    return Flux.just("apple", "banana", "cherry")
        .map { it.uppercase() }
}
```

**Note:** The lambda `{ it.uppercase() }` is applied to each item

### 2.4 Exercises

1. Modify the `hello` endpoint to return your name
2. Change `numbers` to return 1-20 instead of 1-5
3. Add a `filter` to `uppercase` to only return fruits starting with "A"

---

## Step 3: Go to `lesson.crud`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/crud/`

**Files to Open:**
- `controller/TaskController.kt`
- `service/TaskService.kt`
- `repository/TaskRepository.kt`

### 3.1 What You Will Learn

This lesson shows **familiar CRUD patterns** but with reactive types:
- How `Mono<Task>` replaces `Task`
- How `Flux<Task>` replaces `List<Task>`
- Repository pattern with R2DBC

### 3.2 Try These Endpoints (In Order)

#### Step 3.2.1: Create a Task

```bash
curl -X POST http://localhost:8080/api/lesson/crud/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn WebFlux",
    "description": "Complete the tutorial",
    "priority": "HIGH"
  }'
```

**What happens:**
- Task is created in database
- Returns the created task with generated ID
- Return type is `Mono<Task>` (single result)

#### Step 3.2.2: Get All Tasks

```bash
curl http://localhost:8080/api/lesson/crud/tasks
```

**What happens:**
- Returns all tasks in database
- Return type is `Flux<Task>` (multiple results)

**Key Difference from MVC:**
| MVC | WebFlux |
|-----|---------|
| `List<Task>` | `Flux<Task>` |
| Blocks until all loaded | Streams as they load |

#### Step 3.2.3: Get One Task

```bash
curl http://localhost:8080/api/lesson/crud/tasks/1
```

**What happens:**
- Returns task with ID 1
- Return type is `Mono<Task>`

**Note:** If task doesn't exist, returns empty Mono (not null!)

#### Step 3.2.4: Update a Task

```bash
curl -X PUT http://localhost:8080/api/lesson/crud/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn WebFlux (Updated)",
    "description": "Almost done!",
    "priority": "MEDIUM",
    "completed": true
  }'
```

**What happens:**
- Updates task with ID 1
- Returns updated task

#### Step 3.2.5: Delete a Task

```bash
curl -X DELETE http://localhost:8080/api/lesson/crud/tasks/1
```

**What happens:**
- Deletes task with ID 1
- Returns `Mono<Void>` (completion signal)

#### Step 3.2.6: Query Tasks

```bash
curl "http://localhost:8080/api/lesson/crud/tasks/search?completed=false"
```

**What happens:**
- Returns only incomplete tasks
- Uses custom repository method

### 3.3 Code to Study

Open `TaskController.kt` and read:

```kotlin
// Line ~40: Create endpoint
@PostMapping
fun create(@RequestBody request: CreateTaskRequest): Mono<Task> {
    return taskService.create(request)
}
```

**Note:** Returns `Mono<Task>`, not `Task`

Open `TaskService.kt` and read:

```kotlin
// Line ~25: Create service method
fun create(request: CreateTaskRequest): Mono<Task> {
    val task = Task(
        title = request.title,
        description = request.description,
        priority = request.priority
    )
    return taskRepository.save(task)
}
```

**Note:** Repository `.save()` returns `Mono<Task>`

Open `TaskRepository.kt` and read:

```kotlin
@Repository
interface TaskRepository : ReactiveCrudRepository<Task, Long> {
    fun findByCompleted(completed: Boolean): Flux<Task>
    fun findByTitleContainingIgnoreCase(title: String): Flux<Task>
}
```

**Note:** Spring Data automatically implements these methods

### 3.4 Comparison: MVC vs WebFlux

**MVC Style (What You're Used To):**
```java
@GetMapping("/tasks/{id}")
public Task getTask(@PathVariable Long id) {
    return taskService.findById(id);  // Blocks here
}
```

**WebFlux Style (What You're Learning):**
```kotlin
@GetMapping("/tasks/{id}")
fun getTask(@PathVariable id: Long): Mono<Task> {
    return taskService.findById(id)  // Returns immediately
}
```

**Key Insight:** WebFlux returns a "promise" (Mono) instead of blocking

### 3.5 Exercises

1. Create 5 different tasks
2. Mark some as completed
3. Search for completed vs incomplete tasks
4. Try searching by title partial match

---

## Step 4: Go to `lesson.monoFlux.errorHandling`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/errorHandling/`

**File to Open:** `ErrorHandlingController.kt`

### 4.1 What You Will Learn

In reactive streams, **errors are terminal** - once an error occurs, the stream ends. You'll learn:
- How to provide fallback values
- How to retry failed operations
- How to transform exceptions
- How to add timeouts

### 4.2 Try These Endpoints (In Order)

#### Step 4.2.1: onErrorResume - Provide Fallback

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-resume?simulateError=true"
```

**What happens:**
- An error is thrown
- `onErrorResume` catches it
- Returns fallback value instead of crashing

**Key Concept:** Errors don't crash your app if you handle them

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-resume?simulateError=false"
```

**What happens:**
- No error occurs
- Returns normal success value

#### Step 4.2.2: onErrorReturn - Simple Fallback

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-return?simulateError=true"
```

**What happens:**
- Error occurs
- Returns "Fallback value from onErrorReturn"

**Difference from onErrorResume:**
- `onErrorReturn` = Simple fallback value
- `onErrorResume` = Can compute fallback based on error

#### Step 4.2.3: onErrorMap - Transform Exception

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/on-error-map?simulateError=true"
```

**What happens:**
- `RuntimeException` is thrown
- `onErrorMap` transforms it to `IllegalStateException`
- Caller receives the transformed exception

**Use Case:** Hide internal errors, expose domain-specific errors

#### Step 4.2.4: retry - Retry on Failure

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/retry?maxRetries=3"
```

**What happens:**
- First attempt fails
- Second attempt fails
- Third attempt succeeds
- Returns "Success after 3 attempts!"

**Key Concept:** Useful for transient failures (network issues)

#### Step 4.2.5: timeout - Prevent Hanging

```bash
curl "http://localhost:8080/api/lesson/monoFlux/errorHandling/timeout?delayMs=5000&timeoutMs=1000"
```

**What happens:**
- Operation takes 5 seconds
- Timeout is set to 1 second
- Returns "Timeout fallback" after 1 second

**Key Concept:** Never let operations hang indefinitely

### 4.3 Code to Study

Open `ErrorHandlingController.kt` and read:

```kotlin
// Line ~40: onErrorResume example
fun onErrorResume(
    @RequestParam simulateError: Boolean
): Mono<String> {
    return if (simulateError) {
        Mono.error<String>(RuntimeException("Simulated error"))
            .onErrorResume { exception ->
                Mono.just("Error recovered: ${exception.message}")
            }
    } else {
        Mono.just("Success!")
    }
}
```

**Note:** `Mono.error()` creates a Mono that emits an error

```kotlin
// Line ~85: onErrorMap example
fun onErrorMap(
    @RequestParam simulateError: Boolean
): Mono<String> {
    return if (simulateError) {
        Mono.error<String>(RuntimeException("Simulated error"))
            .onErrorMap { exception ->
                IllegalStateException("Transformed: ${exception.message}")
            }
    } else {
        Mono.just("Success!")
    }
}
```

**Note:** Transform one exception type to another

### 4.4 Error Handling Pattern

**The Reactive Error Handling Chain:**

```
Mono/Flux
  ↓
[operations...]
  ↓
(onErrorReturn / onErrorResume / onErrorMap / retry / timeout)
  ↓
Success OR Fallback
```

**Important:** Error handlers go at the END of the chain

### 4.5 Exercises

1. Try `retry` with different maxRetries values
2. Combine `retry` with `timeout`
3. Use `onErrorResume` to return different fallbacks for different errors

---

## Step 5: Go to `lesson.downstream`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/downstream/`

**Files to Open:**
- `controller/DownstreamController.kt`
- `service/DownstreamService.kt`
- `client/DownstreamApiClient.kt`

### 5.1 What You Will Learn

This lesson teaches **WebClient** - the reactive HTTP client:
- Making HTTP requests without blocking
- Combining multiple API calls
- Parallel vs sequential execution

### 5.2 Prerequisites

Ensure Smocker (mock API) is running:
```bash
docker ps | grep smocker
```

If not running:
```bash
docker-compose up -d smocker
```

### 5.3 Try These Endpoints (In Order)

#### Step 5.3.1: Simple GET Request

```bash
curl http://localhost:8080/api/lesson/downstream/posts
```

**What happens:**
- Calls Smocker mock API
- Returns list of posts
- Non-blocking (thread freed while waiting)

#### Step 5.3.2: GET with Path Variable

```bash
curl http://localhost:8080/api/lesson/downstream/posts/1
```

**What happens:**
- Fetches specific post by ID
- Returns single post

#### Step 5.3.3: Parallel Requests with zip

```bash
curl http://localhost:8080/api/lesson/downstream/users/1/enriched
```

**What happens:**
- Makes 3 API calls at once (user, posts, comments)
- Waits for ALL to complete
- Returns combined result

**Key Concept:** `zip` = parallel execution

#### Step 5.3.4: Merging Streams

```bash
curl http://localhost:8080/api/lesson/downstream/merge
```

**What happens:**
- Fetches from multiple sources
- Returns results as they arrive
- Order not guaranteed

**Key Concept:** `merge` = results as they come

### 5.4 Code to Study

Open `DownstreamApiClient.kt` and read:

```kotlin
// Line ~25: WebClient setup
private val webClient = WebClient.builder()
    .baseUrl(smockerUrl)
    .build()
```

**Note:** WebClient is built once and reused

```kotlin
// Line ~35: Simple GET
fun fetchPosts(): Flux<Post> {
    return webClient.get()
        .uri("/posts")
        .retrieve()
        .bodyToFlux(Post::class.java)
}
```

**Note:** `.retrieve()` executes the request

Open `DownstreamService.kt` and read:

```kotlin
// Line ~35: Parallel with zip
fun fetchParallelData(): Mono<Map<String, Any>> {
    val posts = client.fetchPosts().collectList()
    val users = client.fetchUsers().collectList()
    val comments = client.fetchComments().collectList()

    return Mono.zip(posts, users, comments)
        .map { (postList, userList, commentList) ->
            mapOf(
                "posts" to postList,
                "users" to userList,
                "comments" to commentList
            )
        }
}
```

**Note:** `Mono.zip` runs all three in parallel, then combines

### 5.5 WebClient vs RestTemplate

| RestTemplate (Blocking) | WebClient (Non-blocking) |
|-------------------------|--------------------------|
| Thread waits for response | Thread freed during request |
| `ResponseEntity<String>` | `Mono<String>` |
| One thread per request | Few threads for many requests |
| Deprecated in Spring 6+ | Recommended |

### 5.6 Exercises

1. Check Smocker UI at `http://localhost:8081`
2. Modify the parallel endpoint to fetch only posts and users
3. Add error handling to the fetchPosts method

---

## Step 6: Go to `lesson.sqlite` (R2DBC)

**Package Location:** `src/main/kotlin/com/tutorial/lesson/sqlite/`

**Files to Open:**
- `controller/ProductController.kt`
- `service/ProductService.kt`
- `repository/ProductRepository.kt`
- `config/R2dbcConfig.kt`

### 6.1 What You Will Learn

This lesson teaches **R2DBC** - Reactive Relational Database Connectivity:
- Non-blocking database access
- Connection pooling
- Reactive transactions

### 6.2 Try These Endpoints (In Order)

#### Step 6.2.1: Create a Product

```bash
curl -X POST http://localhost:8080/api/lesson/sqlite/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 1299.99,
    "category": "Electronics"
  }'
```

**What happens:**
- Product saved to H2 database (file mode)
- Returns saved product with ID

#### Step 6.2.2: Get All Products

```bash
curl http://localhost:8080/api/lesson/sqlite/products
```

**What happens:**
- Streams all products from database
- Non-blocking query

#### Step 6.2.3: Search Products

```bash
curl "http://localhost:8080/api/lesson/sqlite/products/search?category=Electronics"
```

**What happens:**
- Custom query by category
- Uses parameterized query

#### Step 6.2.4: Try H2 Console

Open your browser and go to:
```
http://localhost:8080/h2-console
```

**Settings:**
- JDBC URL: `jdbc:h2:file:./data/products`
- User: `sa`
- Password: (leave empty)

**What happens:**
- See your data in SQL format
- Run SQL queries directly

### 6.3 Code to Study

Open `R2dbcConfig.kt` and read:

```kotlin
@Configuration
class R2dbcConfig(
    private val r2dbcProperties: R2dbcProperties
) : AbstractR2dbcConfiguration() {

    @Bean
    override fun connectionFactory(): ConnectionFactory {
        val connectionFactory = ConnectionFactories.get(
            ConnectionFactoryOptions.builder()
                .option(ConnectionFactoryOptions.DRIVER, "h2")
                .option(ConnectionFactoryOptions.PROTOCOL, "file")
                .option(ConnectionFactoryOptions.DATABASE, "./data/products")
                .build()
        )

        val poolConfig = ConnectionPoolConfiguration.builder(connectionFactory)
            .maxSize(10)  // Max connections in pool
            .initialSize(2)
            .build()

        return ConnectionPool(poolConfig)
    }
}
```

**Key Points:**
- **Connection Pool** = Reuse connections efficiently
- **maxSize(10)** = Maximum 10 concurrent connections
- **file mode** = Data persists to disk

Open `ProductRepository.kt` and read:

```kotlin
@Repository
interface ProductRepository : ReactiveCrudRepository<Product, Long> {
    @Query("SELECT * FROM products WHERE category = :category")
    fun findByCategory(category: String): Flux<Product>

    @Query("SELECT * FROM products WHERE price BETWEEN :min AND :max")
    fun findByPriceRange(min: BigDecimal, max: BigDecimal): Flux<Product>
}
```

**Note:** `@Query` for custom SQL

### 6.4 R2DBC vs JDBC

| JDBC (Blocking) | R2DBC (Non-blocking) |
|-----------------|----------------------|
| Thread blocks during query | Thread freed during query |
| `ResultSet` | `Flux<Item>` |
| One query = one thread | Many queries = few threads |
| Can't handle many concurrent queries | Handles many concurrent queries easily |

### 6.5 Exercises

1. Create 10 different products
2. Query by price range
3. Check H2 console to see the data
4. Try updating a product

---

## Step 7: Go to `lesson.monoFlux.context`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/context/`

**File to Open:** `ContextController.kt`

### 7.1 What You Will Learn

**Context** replaces thread-local variables in reactive:
- Pass data through the pipeline
- Request tracing (trace IDs)
- User authentication context
- Flows independent of threads

### 7.2 Why Context?

**Problem with Thread-Local:**
```java
// MVC - Thread-local works
ThreadLocal<User> currentUser = ...;
// Same thread handles entire request
```

**Problem in Reactive:**
```kotlin
// Reactive - Thread changes!
ThreadLocal<User> currentUser = ...;
flux.map { ... }  // May run on different thread!
    .publishOn(Schedulers.boundedElastic())  // Thread switch!
```

**Solution - Context:**
```kotlin
// Context flows with the stream, independent of threads
Mono.deferContextual { context ->
    val user = context.get("user")
    // Works on any thread!
}
```

### 7.3 Try These Endpoints (In Order)

#### Step 7.3.1: Write and Read Context

```bash
curl "http://localhost:8080/api/lesson/monoFlux/context/write-and-read?requestId=req-12345"
```

**What happens:**
- Writes `requestId` to context
- Later reads it back
- Context flows through the pipeline

#### Step 7.3.2: Multiple Values in Context

```bash
curl "http://localhost:8080/api/lesson/monoFlux/context/multiple-values"
```

**What happens:**
- Writes requestId, user, and correlationId
- Reads all three back
- Context is immutable (each write creates new context)

#### Step 7.3.3: Context Propagation Through Pipeline

```bash
curl "http://localhost:8080/api/lesson/monoFlux/context/pipeline-propagation?userId=user-123"
```

**What happens:**
- Writes userId to context
- Flows through map, flatMap, map
- Available at every step

#### Step 7.3.4: Real-World - Request Tracing

```bash
curl http://localhost:8080/api/lesson/monoFlux/context/request-tracing
```

**What happens:**
- Generates trace ID and span ID
- Puts them in context
- Available throughout request processing
- Useful for debugging distributed systems

#### Step 7.3.5: Real-World - User Authentication

```bash
curl "http://localhost:8080/api/lesson/monoFlux/context/user-context?username=admin&role=ADMIN"
```

**What happens:**
- Simulates extracting user info from JWT
- Stores in context
- All downstream operations can access it

### 7.4 Code to Study

Open `ContextController.kt` and read:

```kotlin
// Write to context
fun writeAndRead(@RequestParam requestId: String): Mono<String> {
    return Mono.deferContextual { context ->
        val id = context.getOrDefault(REQUEST_ID_KEY, "no-id") as String
        Mono.just("Request ID from context: $id")
    }
        .contextWrite { ctx -> ctx.put(REQUEST_ID_KEY, requestId) }
}
```

**Note:**
- `deferContextual` = Read from context
- `contextWrite` = Write to context
- Context flows DOWNSTREAM (write before read)

```kotlin
// Multiple context writes
.contextWrite { ctx -> ctx.put("requestId", "req-123") }
.contextWrite { ctx -> ctx.put("userId", "user-456") }
.contextWrite { ctx -> ctx.put("traceId", "trace-789") }
```

**Note:** Each `contextWrite` creates a NEW immutable context

### 7.5 Context API Summary

| Operation | Description |
|-----------|-------------|
| `deferContextual { }` | Read from context lazily |
| `contextWrite { }` | Write to context |
| `context.get(key)` | Get value (throws if missing) |
| `context.getOrDefault(key, default)` | Get value or default |
| `context.hasKey(key)` | Check if key exists |

### 7.6 Exercises

1. Add your own key-value pair to context
2. Try reading context before writing (what happens?)
3. Chain multiple contextWrite calls

---

## Step 8: Go to `lesson.monoFlux.blockingToNonBlocking`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/blockingToNonBlocking/`

**File to Open:** `BlockingController.kt`

### 8.1 What You Will Learn

Many libraries are **blocking** (JDBC, file I/O, some APIs). This lesson teaches:
- How to wrap blocking code
- How to move blocking to separate thread pool
- `subscribeOn` vs `publishOn`

### 8.2 The Golden Rule

**NEVER BLOCK IN REACTIVE PIPELINES!**

```kotlin
// BAD - Blocks the event loop thread!
Mono.just("value")
    .map {
        Thread.sleep(1000)  // DON'T DO THIS!
        "processed"
    }

// GOOD - Runs on separate thread
Mono.fromCallable {
    Thread.sleep(1000)  // OK on separate thread
    "processed"
}
.subscribeOn(Schedulers.boundedElastic())
```

### 8.3 Try These Endpoints (In Order)

#### Step 8.3.1: fromCallable - Wrap Blocking Code

```bash
curl "http://localhost:8080/api/lesson/monoFlux/blocking/from-callable?value=42"
```

**What happens:**
- Wraps blocking computation in `fromCallable`
- Runs on `boundedElastic` scheduler
- Event loop thread NOT blocked

#### Step 8.3.2: Simulate Blocking Database Call

```bash
curl "http://localhost:8080/api/lesson/monoFlux/blocking/from-callable-db?userId=123"
```

**What happens:**
- Simulates blocking JDBC call (200ms delay)
- Wrapped in `fromCallable`
- Returns user data

**Real-world use:** Wrap existing JDBC code

#### Step 8.3.3: subscribeOn vs publishOn

```bash
curl http://localhost:8080/api/lesson/monoFlux/blocking/subscribe-on
```

**What happens:**
- `subscribeOn` affects SOURCE (where emission starts)
- Notice thread names in logs

```bash
curl http://localhost:8080/api/lesson/monoFlux/blocking/publish-on
```

**What happens:**
- `publishOn` affects DOWNSTREAM (operators below it)
- Notice thread names change

**Key Difference:**
| subscribeOn | publishOn |
|-------------|-----------|
| Affects source | Affects operators below |
| No matter where placed | Matters where placed |
| Use for blocking source | Use for blocking operations |

#### Step 8.3.4: Run Blocking Tasks in Parallel

```bash
curl http://localhost:8080/api/lesson/monoFlux/blocking/parallel-blocking-tasks
```

**What happens:**
- 3 blocking tasks run in parallel
- Each on separate thread from boundedElastic pool
- Total time ~200ms (not 600ms!)

**Key Benefit:** Parallelism with blocking code

### 8.4 Code to Study

Open `BlockingController.kt` and read:

```kotlin
// fromCallable pattern
fun fromCallable(@RequestParam value: Int): Mono<String> {
    return Mono.fromCallable {
        // This blocks, but it's OK!
        Thread.sleep(100)
        "Computed: ${value * 2}"
    }
        .subscribeOn(Schedulers.boundedElastic())  // Separate thread pool
}
```

**Note:** `boundedElastic()` is designed for blocking I/O

```kotlin
// subscribeOn vs publishOn
fun subscribeOn(): Flux<String> {
    return Flux.create { sink ->
        println("[Source] Thread: ${Thread.currentThread().name}")
        sink.next("Item 1")
        sink.complete()
    }
        .subscribeOn(Schedulers.boundedElastic())  // Affects source
        .doOnNext { println("[map] Thread: ${Thread.currentThread().name}") }
}

fun publishOn(): Flux<String> {
    return Flux.range(1, 3)
        .doOnNext { println("[Before] Thread: ${Thread.currentThread().name}") }
        .publishOn(Schedulers.boundedElastic())  // Switches for operators below
        .doOnNext { println("[After] Thread: ${Thread.currentThread().name}") }
}
```

### 8.5 Schedulers Summary

| Scheduler | Use For |
|-----------|---------|
| `Schedulers.boundedElastic()` | Blocking I/O (JDBC, files) |
| `Schedulers.parallel()` | CPU-intensive work |
| `Schedulers.single()` | Single-threaded work |

### 8.6 Exercises

1. Try removing `subscribeOn` - what happens?
2. Add multiple `publishOn` calls
3. Compare parallel blocking tasks vs sequential

---

## Step 9: Go to `lesson.monoFlux.coldVsHot`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/coldVsHot/`

**File to Open:** `ColdHotController.kt`

### 9.1 What You Will Learn

Publishers can be **cold** or **hot**:
- **Cold** = Each subscriber gets new data
- **Hot** = All subscribers share same data

### 9.2 Analogy

**Cold Publisher (Netflix):**
- Each subscriber starts the movie from beginning
- Your viewing is independent

**Hot Publisher (Live TV):**
- All subscribers see the same thing
- If you join late, you missed the beginning

### 9.3 Try These Endpoints (In Order)

#### Step 9.3.1: Cold Publisher

```bash
curl http://localhost:8080/api/lesson/monoFlux/coldHot/cold-publisher
```

**What happens:**
- Two "subscribers" subscribe
- Each gets independent data sequence
- Notice "subscriber-1" and "subscriber-2" in results

#### Step 9.3.2: Hot Publisher with share()

```bash
curl http://localhost:8080/api/lesson/monoFlux/coldHot/share-operator
```

**What happens:**
- `share()` converts cold to hot
- Both subscribers share same sequence
- Late subscriber misses early emissions

#### Step 9.3.3: Cache for Late Subscribers

```bash
curl http://localhost:8080/api/lesson/monoFlux/coldHot/cache-operator
```

**What happens:**
- `cache()` remembers all emitted values
- Late subscriber gets ALL cached values
- Unlike `share()` where late subscribers miss data

#### Step 9.3.4: Comparison Side-by-Side

```bash
curl http://localhost:8080/api/lesson/monoFlux/coldHot/comparison
```

**What happens:**
- Shows cold vs hot side-by-side
- Cold: independent sequences
- Hot: shared sequence

### 9.4 Code to Study

Open `ColdHotController.kt` and read:

```kotlin
// Cold publisher
val coldFlux = Flux.defer {
    val count = counter.incrementAndGet()
    println("[Cold] Creating flux instance #$count")
    Flux.just("A", "B", "C")
}
// Each subscriber triggers defer again
```

**Note:** `defer()` = recreate for each subscriber

```kotlin
// Hot publisher
val hotFlux = Flux.interval(Duration.ofMillis(100))
    .take(3)
    .share()  // Makes it HOT!
```

**Note:** `share()` = multicast to all subscribers

```kotlin
// Cache publisher
val cachedFlux = Flux.defer {
    println("Running expensive computation...")
    Flux.just("Result-1", "Result-2")
}
.cache()  // Caches all values
```

**Note:** `cache()` = remember values for late subscribers

### 9.5 When to Use What?

| Publisher | Use Case |
|-----------|----------|
| Cold (default) | Most cases, independent data per subscriber |
| `share()` | Expensive computation, multiple subscribers OK |
| `cache()` | Expensive computation, late subscribers need all data |

### 9.6 Operators Comparison

| Operator | Behavior | Late Subscribers |
|----------|----------|------------------|
| None (Cold) | New data for each | Gets fresh data |
| `share()` | Multicast | Misses early data |
| `cache()` | Cache all | Gets all data |
| `replay(n)` | Cache last n | Gets last n |

### 9.7 Exercises

1. Try cache with TTL (time-to-live)
2. Compare share() vs cache() behavior
3. Create your own hot publisher

---

## Step 10: Go to `lesson.monoFlux.backpressure`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/monoFlux/backpressure/`

**File to Open:** `BackpressureController.kt`

### 10.1 What You Will Learn

**Backpressure** = Consumer controls how fast producer emits:
- Prevents overwhelming slow consumers
- Avoids out-of-memory errors
- Strategies: buffer, drop, latest

### 10.2 The Problem

```
Producer (Fast) → [???] → Consumer (Slow)
                    ↓
                Memory overflow!
```

**Without Backpressure:**
- Producer emits 1000 items/second
- Consumer processes 100 items/second
- Buffer grows → OOM!

**With Backpressure:**
- Consumer says "I can only take 100"
- Producer slows down or drops excess

### 10.3 Try These Endpoints (In Order)

#### Step 10.3.1: Buffer Strategy

```bash
curl "http://localhost:8080/api/lesson/monoFlux/backpressure/buffer?producerDelay=10&consumerDelay=100"
```

**What happens:**
- Producer emits every 10ms
- Consumer processes every 100ms
- Excess items are **buffered**
- Watch `bufferSize` grow

**Risk:** Buffer can grow indefinitely!

#### Step 10.3.2: Drop Strategy

```bash
curl "http://localhost:8080/api/lesson/monoFlux/backpressure/drop?producerDelay=10&consumerDelay=100"
```

**What happens:**
- Producer emits fast
- Consumer processes slow
- **Excess items are dropped**
- Watch `dropped` count

**Use Case:** Real-time data where old data is worthless

#### Step 10.3.3: Latest Strategy

```bash
curl "http://localhost:8080/api/lesson/monoFlux/backpressure/latest?producerDelay=10&consumerDelay=100"
```

**What happens:**
- Producer emits fast
- Consumer processes slow
- **Only latest item is kept**
- Intermediate items dropped

**Use Case:** State updates (only current state matters)

#### Step 10.3.4: Rate Limiting

```bash
curl "http://localhost:8080/api/lesson/monoFlux/backpressure/rate-limit?elements=2&periodMs=1000"
```

**What happens:**
- Producer wants to emit fast
- Limited to 2 elements per second
- Notice timing in logs

**Use Case:** API rate limits

#### Step 10.3.5: Practical - UI Updates

```bash
curl http://localhost:8080/api/lesson/monoFlux/backpressure/practical-ui-updates
```

**What happens:**
- Stock prices arrive every 50ms
- UI only updates every 500ms
- Uses `sample()` to throttle
- Prevents UI lag

### 10.4 Code to Study

Open `BackpressureController.kt` and read:

```kotlin
// Buffer strategy
fun buffer(
    producerDelay: Long,
    consumerDelay: Long
): Flux<Map<String, Any>> {
    return Flux.interval(Duration.ofMillis(producerDelay))
        .onBackpressureBuffer()  // Buffer excess
        .map { tick ->
            Thread.sleep(consumerDelay)
            mapOf("tick" to tick, "bufferSize" to ...)
        }
}
```

```kotlin
// Drop strategy
fun drop(
    producerDelay: Long,
    consumerDelay: Long
): Flux<Map<String, Any>> {
    return Flux.interval(Duration.ofMillis(producerDelay))
        .onBackpressureDrop { dropped ->
            println("Dropped: $dropped")
        }
        .map { ... }
}
```

```kotlin
// Latest strategy
fun latest(
    producerDelay: Long,
    consumerDelay: Long
): Flux<Map<String, Any>> {
    return Flux.interval(Duration.ofMillis(producerDelay))
        .onBackpressureLatest()  // Keep only latest
        .map { ... }
}
```

### 10.5 Backpressure Strategies

| Strategy | Behavior | Use Case |
|----------|----------|----------|
| `onBackpressureBuffer()` | Buffer all | When you can afford memory |
| `onBackpressureBuffer(size)` | Buffer up to size | Limited memory |
| `onBackpressureDrop()` | Drop oldest | Real-time, old data worthless |
| `onBackpressureLatest()` | Keep latest | State updates |
| `delayElements()` | Slow down producer | Rate limiting |

### 10.6 Throttling vs Backpressure

| Throttling | Backpressure |
|------------|--------------|
| Producer slows down | Consumer pulls data |
| Proactive | Reactive |
| `sample()`, `delayElements()` | `onBackpressureBuffer()`, etc. |

### 10.7 Exercises

1. Try buffer with size limit
2. Compare all three strategies (buffer, drop, latest)
3. Create a rate-limited stream

---

## Step 11: Go to `lesson.kafka`

**Package Location:** `src/main/kotlin/com/tutorial/lesson/kafka/`

**Files to Open:**
- `controller/KafkaController.kt`
- `producer/KafkaProducerService.kt`
- `consumer/KafkaConsumerService.kt`

### 11.1 What You Will Learn

**Event-driven architecture** with reactive Kafka:
- Publishing events to topics
- Consuming events from topics
- Non-blocking event streaming

### 11.2 Prerequisites

```bash
# Ensure Kafka is running
docker ps | grep kafka

# If not running
docker-compose up -d kafka zookeeper
```

### 11.3 Kafka Basics

**Producer** = Sends events to topics
**Consumer** = Subscribes to topics and processes events
**Topic** = Event channel (e.g., "task-events", "order-events")

### 11.4 Try These Endpoints (In Order)

#### Step 11.4.1: Publish Task Event

```bash
curl -X POST http://localhost:8080/api/lesson/kafka/publish/task \
  -H "Content-Type: application/json" \
  -d '{
    "taskId": 123,
    "eventType": "TASK_CREATED",
    "title": "New task"
  }'
```

**What happens:**
- Event published to "task-events" topic
- Returns correlation metadata
- Check console for consumer logs

#### Step 11.4.2: Publish Order Event

```bash
curl -X POST http://localhost:8080/api/lesson/kafka/publish/order \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "order-123",
    "eventType": "ORDER_PLACED",
    "amount": 99.99
  }'
```

**What happens:**
- Event published to "order-events" topic
- Consumer processes it

#### Step 11.4.3: Publish Batch Events

```bash
curl -X POST http://localhost:8080/api/lesson/kafka/publish/batch/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "events": [
      {"taskId": 1, "eventType": "TASK_CREATED", "title": "Task 1"},
      {"taskId": 2, "eventType": "TASK_CREATED", "title": "Task 2"},
      {"taskId": 3, "eventType": "TASK_CREATED", "title": "Task 3"}
    ]
  }'
```

**What happens:**
- Multiple events sent efficiently
- Consumer processes each

### 11.5 Code to Study

Open `KafkaProducerService.kt` and read:

```kotlin
fun sendTaskEvent(event: TaskEvent): Mono<SenderResult<Void>> {
    val record = SenderRecord.create(
        ProducerRecord(KafkaConfig.TASK_TOPIC, event.taskId.toString(), event),
        correlationId
    ) as SenderRecord<String, Any, String>

    return kafkaSender.send(Mono.just(record))
        .next()  // Flux to Mono
        .doOnNext { result ->
            val metadata = result.recordMetadata()
            logger.info("Sent to partition ${metadata.partition()}, offset ${metadata.offset()}")
        }
}
```

**Note:**
- `SenderRecord` wraps record with correlation data
- Returns `Mono<SenderResult>` for async confirmation

Open `KafkaConsumerService.kt` and read:

```kotlin
fun consumeTaskEvents(): Flux<ConsumerAck> {
    return kafkaReceiver.receive()
        .filter { it.topic() == KafkaConfig.TASK_TOPIC }
        .flatMap { record ->
            processTaskEvent(record)
                .map { processed ->
                    record.receiverOffset().acknowledge()  // Commit offset
                    ConsumerAck(...)
                }
                .onErrorResume { error ->
                    record.receiverOffset().acknowledge()  // Still commit
                    Mono.just(ConsumerAck(...))
                }
        }
}
```

**Note:**
- `receive()` = Infinite stream of records
- `acknowledge()` = Manual offset commit
- `onErrorResume` = Error handling per record

### 11.6 Kafka in Reactive vs Traditional

| Traditional Kafka | Reactive Kafka |
|-------------------|----------------|
| Poll for records | Stream of records |
| Blocking | Non-blocking |
| Manual thread management | Scheduler-based |
| `KafkaConsumer` | `KafkaReceiver` |
| `KafkaProducer` | `KafkaSender` |

### 11.7 Key Concepts

**Offset:**
- Position in topic
- Like a bookmark

**Partition:**
- Topic divided into partitions
- Parallel processing

**Consumer Group:**
- Multiple consumers share load
- Each partition assigned to one consumer

**Acknowledgment:**
- Tell Kafka "I processed this message"
- Can commit offset manually

### 11.8 Exercises

1. Publish multiple task events
2. Check consumer logs
3. Try publishing without consumer running

---

## Step 12: Review & Practice

### 12.1 Concepts Checklist

- [ ] Mono vs Flux
- [ ] Reactive CRUD operations
- [ ] WebClient for HTTP
- [ ] R2DBC for database
- [ ] Error handling patterns
- [ ] Context propagation
- [ ] Wrapping blocking code
- [ ] Cold vs Hot publishers
- [ ] Backpressure strategies
- [ ] Kafka event streaming

### 12.2 Build Something

Combine what you've learned:

**Idea 1: Task Management with Notifications**
1. Create task (CRUD)
2. Publish to Kafka (Kafka)
3. Send notification via WebClient (Downstream)
4. Handle errors gracefully (Error Handling)

**Idea 2: Product Catalog with Cache**
1. Products in database (R2DBC)
2. Cache with share/cache (Cold/Hot)
3. Search via WebClient (Downstream)
4. Add tracing (Context)

### 12.3 Common Patterns Summary

**Pattern 1: Service Layer**
```kotlin
@Service
class MyService(
    private val repository: MyRepository,
    private val webClient: WebClient
) {
    fun getData(): Mono<Item> {
        return repository.findById(id)
            .switchIfEmpty(
                webClient.fetch().flatMap { repository.save(it) }
            )
    }
}
```

**Pattern 2: Error Handling**
```kotlin
fun operation(): Mono<Result> {
    return doSomething()
        .timeout(Duration.ofSeconds(5))
        .retry(3)
        .onErrorResume { fallback() }
}
```

**Pattern 3: Parallel Execution**
```kotlin
fun combined(): Mono<Combined> {
    return Mono.zip(
        fetchA(),
        fetchB(),
        fetchC()
    ).map { (a, b, c) -> combine(a, b, c) }
}
```

### 12.4 Next Steps

1. **Explore More Operators**
   - `scan()` - Aggregate values
   - `window()` - Group into batches
   - `groupBy()` - Partition by key

2. **Advanced Topics**
   - Custom schedulers
   - Retry with backoff
   - Circuit breakers
   - Reactive security

3. **Production Readiness**
   - Metrics (Micrometer)
   - Tracing (OpenTelemetry)
   - Testing (StepVerifier)
   - Performance tuning

---

## Troubleshooting

### Application won't start
```bash
# Check if Kafka is running
docker ps | grep kafka

# Check port conflicts
lsof -i :8080

# Clean and rebuild
./gradlew clean build
```

### Tests failing
```bash
# Ensure @EnableR2dbcRepositories is present
# Check component scan includes lesson packages
```

### Kafka messages not consuming
```bash
# Check consumer group
kafka-consumer-groups --bootstrap-server localhost:9092 --list

# Describe consumer group
kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group reactive-tutorial-group
```

### H2 database not found
```bash
# Check data directory exists
ls -la ./data/

# Check connection URL in application.properties
cat src/main/resources/application.properties | grep r2dbc
```

---

## Summary

You've learned:
1. **Mono/Flux basics** - Reactive building blocks
2. **CRUD with R2DBC** - Non-blocking database
3. **WebClient** - Reactive HTTP client
4. **Error handling** - Graceful degradation
5. **Context** - Request-scoped data
6. **Blocking wrappers** - Integrating blocking code
7. **Cold/Hot publishers** - Data sharing
8. **Backpressure** - Flow control
9. **Kafka** - Event streaming

You're now ready to build reactive microservices with Kotlin Spring Boot WebFlux!
