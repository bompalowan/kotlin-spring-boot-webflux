# Kotlin WebFlux Tutorial - Learner's Guide

## Target Audience

This tutorial is designed for **Java Spring Boot MVC developers** who want to learn **Kotlin Spring Boot WebFlux**. You should already be familiar with:

- Spring Boot (MVC)
- Java basics
- RESTful APIs
- Basic database concepts

## Learning Objectives

By the end of this tutorial, you will understand:

1. **Reactive Programming** fundamentals with Project Reactor (Mono/Flux)
2. **Kotlin** language features for Spring development
3. **Non-blocking I/O** and why it matters
4. **R2DBC** for reactive database access
5. **Event-driven architecture** with Kafka
6. **Error handling, backpressure, and context** in reactive streams

---

## Project Structure Overview

```
com.tutorial.lesson/
├── crud/              # Lesson 1: RESTful CRUD with reactive patterns
├── downstream/        # Lesson 2: External API integration (WebClient)
├── sqlite/            # Lesson 3: R2DBC database integration
├── kafka/             # Lesson 4: Event streaming with Kafka
└── monoFlux/          # Lesson 5: Mono/Flux concepts
    ├── basics/
    ├── errorHandling/
    ├── context/
    ├── blockingToNonBlocking/
    ├── coldVsHot/
    ├── backpressure/
    └── advanced/
```

---

## Learning Path

### Phase 1: Foundation (Start Here)

#### 1. Start with Mono/Flux Basics
**URL:** `http://localhost:8080/swagger-ui.html` → Lesson 5 - Mono/Flux Basics

Begin with understanding **Mono** (0-1 result) and **Flux** (0-N results):

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/basics/hello` | Simple Mono return |
| `GET /api/lesson/monoFlux/basics/numbers` | Flux emits multiple values |
| `GET /api/lesson/monoFlux/basics/map` | Transforming data |
| `GET /api/lesson/monoFlux/basics/flatmap` | Working with async operations |
| `GET /api/lesson/monoFlux/basics/filter` | Filtering reactive streams |

**Key Concepts:**
- **Mono** = Single or no result (`Optional` on steroids)
- **Flux** = Stream of 0 to N results
- Operations are **lazy** (nothing happens until subscription)
- **Declarative** programming (describe WHAT, not HOW)

---

### Phase 2: CRUD Operations (Familiar Ground)

#### 2. RESTful CRUD with Reactive Patterns
**URL:** Swagger UI → Lesson 1 - CRUD

This is your comfort zone - RESTful APIs but with reactive return types:

| Operation | Endpoint | Return Type |
|-----------|----------|-------------|
| Create | `POST /api/lesson/crud/tasks` | `Mono<Task>` |
| Read All | `GET /api/lesson/crud/tasks` | `Flux<Task>` |
| Read One | `GET /api/lesson/crud/tasks/{id}` | `Mono<Task>` |
| Update | `PUT /api/lesson/crud/tasks/{id}` | `Mono<Task>` |
| Delete | `DELETE /api/lesson/crud/tasks/{id}` | `Mono<Void>` |

**Key Differences from MVC:**
| MVC | WebFlux |
|-----|---------|
| `Task` | `Mono<Task>` |
| `List<Task>` | `Flux<Task>` |
| `void` | `Mono<Void>` |
| Blocking | Non-blocking |

**Practice:**
1. Create tasks via POST
2. Filter tasks by completion status
3. Search tasks by title
4. Update a task and see the reactive response

---

### Phase 3: External API Integration

#### 3. WebClient for Downstream APIs
**URL:** Swagger UI → Lesson 2 - Downstream

Learn to call external APIs without blocking threads:

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/downstream/posts` | Basic GET request |
| `GET /api/lesson/downstream/posts/{id}` | GET with path variable |
| `GET /api/lesson/downstream/parallel` | Parallel requests with zip |
| `GET /api/lesson/downstream/merge` | Merging multiple streams |

**Key Concepts:**
- **WebClient** = Reactive HTTP client (replaces RestTemplate)
- **Non-blocking** = Thread freed while waiting for response
- **zip()** = Wait for multiple requests to complete
- **merge()** = Combine results as they arrive

**Practice:**
1. Ensure Smocker is running (`docker-compose up smocker`)
2. Fetch posts from the mock API
3. Make parallel requests and compare timing
4. Merge streams from different sources

---

### Phase 4: Database with R2DBC

#### 4.1 Reactive Database Access
**URL:** Swagger UI → Lesson 3 - SQLite (R2DBC)

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/sqlite/products` | Query all products |
| `POST /api/lesson/sqlite/products` | Insert product |
| `GET /api/lesson/sqlite/products/search` | Custom query |
| `GET /api/lesson/sqlite/products/transaction` | Reactive transactions |

**R2DBC vs JDBC:**
| JDBC (Blocking) | R2DBC (Non-blocking) |
|-----------------|----------------------|
| Thread blocks waiting for DB | Thread freed during query |
| One connection = One thread | Few threads handle many requests |
| `ResultSet` | `Flux` of results |

**Key Concepts:**
- **Connection Pool** = Reuse database connections efficiently
- **ReactiveCrudRepository** = Spring Data R2DBC base interface
- **@Transactional** = Works differently in reactive (requires chained operators)

**Practice:**
1. Create, read, update, delete products
2. Try the transaction endpoint
3. Check H2 console at `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:file:./data/products`

---

### Phase 5: Error Handling

#### 5.1 Error Recovery Patterns
**URL:** Swagger UI → Lesson 5 - Error Handling

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/errorHandling/on-error-resume` | Provide fallback value |
| `GET /api/lesson/monoFlux/errorHandling/on-error-return` | Simple fallback |
| `GET /api/lesson/monoFlux/errorHandling/on-error-map` | Transform exception |
| `GET /api/lesson/monoFlux/errorHandling/retry` | Retry on failure |
| `GET /api/lesson/monoFlux/errorHandling/timeout` | Prevent hanging operations |

**Key Concepts:**
- **Errors are terminal** in reactive (stream ends on error)
- Use **operators** to handle errors gracefully
- **retry()** = Resubscribe to source
- **timeout()** = Fail if operation takes too long

---

### Phase 6: Advanced Concepts

#### 6.1 Context Propagation
**URL:** Swagger UI → Lesson 5 - Context

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/context/write-and-read` | Basic context usage |
| `GET /api/lesson/monoFlux/context/pipeline-propagation` | Context flows through pipeline |
| `GET /api/lesson/monoFlux/context/request-tracing` | Real-world: trace IDs |

**Why Context?**
- Replace **thread-local** variables (don't work with reactive)
- **Request-scoped** data (user ID, trace ID, auth)
- Flows with your stream, independent of threads

#### 6.2 Blocking to Non-Blocking
**URL:** Swagger UI → Lesson 5 - Blocking to Non-Blocking

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/blocking/from-callable` | Wrap blocking code |
| `GET /api/lesson/monoFlux/blocking/subscribe-on` | Control execution thread |
| `GET /api/lesson/monoFlux/blocking/parallel-blocking-tasks` | Run blocking in parallel |

**Key Rule:** Never block in reactive pipelines!

```kotlin
// BAD - Blocks the event loop thread
Mono.just("value")
    .map { Thread.sleep(1000); "processed" }

// GOOD - Runs on separate thread pool
Mono.fromCallable { Thread.sleep(1000); "processed" }
    .subscribeOn(Schedulers.boundedElastic())
```

#### 6.3 Cold vs Hot Publishers
**URL:** Swagger UI → Lesson 5 - Cold vs Hot

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/coldHot/cold-publisher` | Each subscriber gets new data |
| `GET /api/lesson/monoFlux/coldHot/share-operator` | Convert cold to hot |
| `GET /api/lesson/monoFlux/coldHot/cache-operator` | Cache for late subscribers |
| `GET /api/lesson/monoFlux/coldHot/comparison` | Side-by-side comparison |

**Understanding:**
- **Cold** = New data for each subscriber (like a function call)
- **Hot** = Same data for all subscribers (like a radio broadcast)
- **share()** = Make cold publisher hot
- **cache()** = Remember all emitted values

#### 6.4 Backpressure
**URL:** Swagger UI → Lesson 5 - Backpressure

| Endpoint | What You'll Learn |
|----------|-------------------|
| `GET /api/lesson/monoFlux/backpressure/buffer` | Buffer excess items |
| `GET /api/lesson/monoFlux/backpressure/drop` | Drop excess items |
| `GET /api/lesson/monoFlux/backpressure/latest` | Keep only latest |
| `GET /api/lesson/monoFlux/backpressure/practical-api-throttling` | Real-world: rate limiting |

**Why Backpressure?**
- Producer faster than consumer = Memory issues
- **Consumer controls flow** (pull, not push)
- Prevents **out-of-memory** errors

---

### Phase 7: Event-Driven Architecture

#### 7.1 Kafka with Reactive Streams
**URL:** Swagger UI → Lesson 4 - Kafka

**Prerequisites:**
```bash
docker-compose up kafka zookeeper
```

| Endpoint | What You'll Learn |
|----------|-------------------|
| `POST /api/lesson/kafka/publish/task` | Publish task event |
| `POST /api/lesson/kafka/publish/order` | Publish order event |
| `POST /api/lesson/kafka/publish/batch` | Batch publishing |

**Key Concepts:**
- **Producer** = Sends events to topics
- **Consumer** = Subscribes to topics and processes events
- **Topics** = Event channels (e.g., "task-events", "order-events")
- **Non-blocking** = Send/receive without blocking threads

**Architecture:**
```
Producer → Kafka Topic → Consumer
   ↓                        ↓
Non-blocking          Non-blocking
```

---

## Running the Project

### 1. Start Infrastructure

```bash
# Terminal 1: Start Kafka and Smocker
docker-compose up kafka zookeeper smocker

# Terminal 2: Start the application
./gradlew bootRun
```

### 2. Access Swagger UI

Open: `http://localhost:8080/swagger-ui.html`

### 3. Try the Lessons

Start with **Lesson 5 - Mono/Flux Basics** to understand reactive fundamentals.

---

## Common Patterns for Java Developers

### Pattern 1: From Imperative to Declarative

**Imperative (Java MVC):**
```java
public List<Task> findCompletedTasks() {
    List<Task> all = taskRepository.findAll();
    List<Task> result = new ArrayList<>();
    for (Task task : all) {
        if (task.isCompleted()) {
            result.add(task);
        }
    }
    return result;
}
```

**Declarative (Kotlin WebFlux):**
```kotlin
fun findCompletedTasks(): Flux<Task> {
    return taskRepository.findAll()
        .filter { it.completed }
}
```

### Pattern 2: Null Handling

**Java:**
```java
Task task = taskRepository.findById(id);
if (task != null) {
    return task;
} else {
    return Task.default();
}
```

**Kotlin Reactive:**
```kotlin
return taskRepository.findById(id)
    .switchIfEmpty(Mono.just(Task.default()))
```

### Pattern 3: Parallel Execution

**Java (CompletableFuture):**
```java
CompletableFuture<User> userFuture = getUserAsync(id);
CompletableFuture<Orders> ordersFuture = getOrdersAsync(id);

CompletableFuture.combine(userFuture, ordersFuture)
    .thenApply(result -> combine(result));
```

**Kotlin Reactive:**
```kotlin
Mono.zip(userFuture, ordersFuture)
    .map { (user, orders) -> combine(user, orders) }
```

---

## Key Mental Model Shifts

| MVC Mindset | WebFlux Mindset |
|--------------|-----------------|
| "I'll wait for the result" | "I'll get a Mono/Flux" |
| "Thread per request" | "Thread per CPU core" |
| "Blocking is normal" | "Blocking is bad" |
| "List of results" | "Flux of results" |
| "Null = empty" | "Mono.empty() = no value" |

---

## Testing Your Understanding

### Quiz: Are You Thinking Reactively?

1. **You need to call 3 APIs and combine results. What do you use?**
   - ❌ Call sequentially, wait for each
   - ✅ Use `Mono.zip()` or `Flux.merge()`

2. **A database query might return no results. What do you return?**
   - ❌ `null`
   - ✅ `Mono.empty()` or `Flux.empty()`

3. **You have a blocking library (JDBC). How do you use it?**
   - ❌ Call directly in `map()`
   - ✅ Wrap in `Mono.fromCallable()` with `subscribeOn()`

4. **Your stream is emitting too fast for the consumer. What do you do?**
   - ❌ Nothing, hope for the best
   - ✅ Use backpressure strategies

---

## Additional Resources

### Code Locations by Concept

| Concept | Package |
|---------|---------|
| Basic CRUD | `lesson.crud` |
| WebClient | `lesson.downstream` |
| R2DBC Database | `lesson.sqlite` |
| Kafka Events | `lesson.kafka` |
| Mono/Flux Basics | `lesson.monoFlux.basics` |
| Error Handling | `lesson.monoFlux.errorHandling` |
| Context | `lesson.monoFlux.context` |
| Blocking Wrappers | `lesson.monoFlux.blockingToNonBlocking` |
| Cold/Hot Publishers | `lesson.monoFlux.coldVsHot` |
| Backpressure | `lesson.monoFlux.backpressure` |
| Advanced Operators | `lesson.monoFlux.advanced` |

### Docker Services

| Service | Port | Purpose |
|---------|------|---------|
| Kafka | 9092 | Event streaming |
| Zookeeper | 2181 | Kafka coordination |
| Smocker | 8081 | Mock API server |
| H2 Console | 8080 | Database browser |

---

## Tips for Success

1. **Start with Basics** - Don't skip Mono/Flux fundamentals
2. **Use Swagger UI** - Interactive exploration is best for learning
3. **Read the Code** - Each controller has detailed comments
4. **Experiment** - Modify endpoints and see what breaks
5. **Think in Streams** - Data flows, not objects
6. **Embrace Kotlin** - Null safety, extensions, coroutines integration

---

## Next Steps After This Tutorial

1. **Spring WebFlux Official Docs** - Deep dive into the framework
2. **Project Reactor Reference** - Complete operator catalog
3. **Reactive Streams Specification** - Understand the standard
4. **Kotlin Coroutines** - Bridge reactive and coroutine worlds
5. **R2DBC Drivers** - PostgreSQL, MySQL, SQL Server variants

---

## Troubleshooting

### Issue: Application won't start
- Check Kafka is running: `docker ps | grep kafka`
- Check port conflicts: `lsof -i :8080`

### Issue: Tests failing
- Ensure `@EnableR2dbcRepositories` is present
- Check component scan includes lesson packages

### Issue: Kafka messages not consuming
- Verify consumer group ID configuration
- Check topic exists: `kafka-topics --list --bootstrap-server localhost:9092`

---

## Summary Checklist

- [ ] Completed Mono/Flux Basics
- [ ] Understood CRUD with reactive types
- [ ] Used WebClient for external APIs
- [ ] Implemented R2DBC repository
- [ ] Handled errors reactively
- [ ] Used context for request tracing
- [ ] Wrapped blocking code correctly
- [ ] Distinguished cold vs hot publishers
- [ ] Applied backpressure strategies
- [ ] Published/consumed Kafka events

**Congratulations!** You're now ready to build reactive microservices with Kotlin Spring Boot WebFlux.
