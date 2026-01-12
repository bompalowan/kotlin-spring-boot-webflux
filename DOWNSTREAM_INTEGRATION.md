# Downstream API Integration Guide

This guide explains how to use the downstream API integration features in this application.

## Overview

The application integrates with external downstream APIs for:
- **User Management**: Fetching user information
- **Product Catalog**: Accessing product data
- **Enriched Data**: Combining multiple data sources

## Architecture

```
┌─────────────────────┐
│  Spring Boot App    │
│  (Port 8080)        │
└──────────┬──────────┘
           │
           │ WebClient
           ↓
┌─────────────────────┐
│  Smocker Mock API   │
│  (Port 8180)        │
└─────────────────────┘
```

## Package Structure

```
com.tutorial.downstream/
├── client/
│   └── DownstreamApiClient.kt      # WebClient for API calls
├── controller/
│   └── DownstreamController.kt     # REST endpoints
├── model/
│   └── DownstreamModels.kt         # Data models
└── service/
    └── DownstreamService.kt        # Business logic
```

## Setup Instructions

### 1. Start Smocker Mock Server

```bash
# Start Docker Compose
docker-compose up -d smocker

# Wait for Smocker to be ready
sleep 5

# Initialize mock data
chmod +x init-smocker-mocks.sh
./init-smocker-mocks.sh
```

### 2. Verify Smocker is Running

```bash
# Check Smocker health
curl http://localhost:8082/version

# Access Smocker Admin UI
open http://localhost:8082
```

### 3. Start the Spring Boot Application

```bash
./gradlew bootRun
```

## API Endpoints

### User Endpoints

#### Get User by ID
```bash
GET /api/downstream/users/{userId}

# Example
curl http://localhost:8080/api/downstream/users/1

# Response
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0123"
}
```

#### Get All Users
```bash
GET /api/downstream/users

# Example
curl http://localhost:8080/api/downstream/users

# Response
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "+1-555-0123"
  },
  {
    "id": 2,
    "name": "Jane Smith",
    "email": "jane.smith@example.com",
    "phone": "+1-555-0124"
  }
]
```

### Product Endpoints

#### Get Product by ID
```bash
GET /api/downstream/products/{productId}

# Example
curl http://localhost:8080/api/downstream/products/101

# Response
{
  "id": 101,
  "name": "Laptop",
  "price": 999.99,
  "description": "High-performance laptop",
  "category": "Electronics"
}
```

#### Get All Products
```bash
GET /api/downstream/products

# Example
curl http://localhost:8080/api/downstream/products
```

#### Search Products by Category
```bash
GET /api/downstream/products/search?category={category}

# Example
curl "http://localhost:8080/api/downstream/products/search?category=Electronics"
```

### Enriched Data Endpoint

#### Get Enriched User Data
```bash
GET /api/downstream/users/{userId}/enriched

# Example
curl http://localhost:8080/api/downstream/users/1/enriched

# Response
{
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "+1-555-0123"
  },
  "recentProducts": [
    {
      "id": 101,
      "name": "Laptop",
      "price": 999.99,
      "description": "High-performance laptop",
      "category": "Electronics"
    }
  ]
}
```

## Configuration

### Application Properties

Located in `src/main/resources/application.properties`:

```properties
# Downstream API Configuration
downstream.api.base-url=http://localhost:8180
downstream.api.timeout=5000
```

### Environment Variables

You can override configuration using environment variables:

```bash
# Change base URL
export DOWNSTREAM_API_BASE_URL=http://other-host:8180

# Change timeout (in milliseconds)
export DOWNSTREAM_API_TIMEOUT=10000

./gradlew bootRun
```

## Features

### 1. Resilience

The client includes built-in resilience features:

- **Timeout**: Configurable timeout for all requests
- **Fallback**: Returns fallback data when API is unavailable
- **Error Handling**: Graceful degradation on errors
- **Logging**: Comprehensive logging for debugging

### 2. Reactive Programming

All API calls are fully reactive using:
- `Mono<T>` for single values
- `Flux<T>` for multiple values
- Non-blocking I/O with WebClient

### 3. Combining Data Sources

The `getEnrichedUserData` endpoint demonstrates combining multiple reactive streams:

```kotlin
val userMono = downstreamApiClient.getUserById(userId)
val productsFlux = downstreamApiClient.getAllProducts().take(3)

return userMono.zipWith(productsFlux.collectList())
    .map { tuple ->
        EnrichedUserData(
            user = tuple.t1,
            recentProducts = tuple.t2
        )
    }
```

## Testing with Smocker

### Adding New Mocks

Via Admin UI (http://localhost:8082):
1. Click "Add Mock"
2. Define request matcher
3. Define response
4. Save

Via API:
```bash
curl -X POST http://localhost:8082/mocks \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "method": "GET",
      "path": "/api/users/10"
    },
    "response": {
      "status": 200,
      "headers": {
        "Content-Type": ["application/json"]
      },
      "body": "{\"id\":10,\"name\":\"New User\",\"email\":\"new@example.com\"}"
    }
  }'
```

### Simulating Errors

Add error responses:
```bash
curl -X POST http://localhost:8082/mocks \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "method": "GET",
      "path": "/api/users/error"
    },
    "response": {
      "status": 500,
      "body": "{\"error\":\"Internal Server Error\"}"
    }
  }'
```

### Viewing Request History

Check what requests your app made:
```bash
curl http://localhost:8082/mocks/history
```

Or view in the Admin UI at http://localhost:8082

## Swagger UI

All downstream endpoints are documented in Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

Look for the "Downstream API Integration" section.

## Troubleshooting

### Smocker Not Starting

```bash
# Check if port is already in use
lsof -i :8180
lsof -i :8181

# Stop conflicting services
docker-compose down

# Start fresh
docker-compose up -d smocker
```

### Connection Refused Errors

```bash
# Check if Smocker is running
docker-compose ps

# Check logs
docker-compose logs smocker

# Reinitialize mocks
./init-smocker-mocks.sh
```

### Timeout Errors

Increase timeout in `application.properties`:
```properties
downstream.api.timeout=10000
```

## Development Tips

### 1. Testing Locally

Use Smocker to test different scenarios:
- Success responses
- Error responses (400, 404, 500)
- Slow responses (add delays)
- Network failures

### 2. Integration Tests

Create integration tests that use Smocker:

```kotlin
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class DownstreamIntegrationTest {
    
    @Test
    fun `should fetch user from downstream API`() {
        // Arrange: Setup Smocker mock
        
        // Act: Call your endpoint
        
        // Assert: Verify results
    }
}
```

### 3. Production Configuration

For production, update `application.properties`:
```properties
downstream.api.base-url=https://api.production.com
downstream.api.timeout=3000
```

## Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Remove mock data
rm -rf smocker-data
```

## Next Steps

1. ✅ Start Smocker: `docker-compose up -d smocker`
2. ✅ Initialize mocks: `./init-smocker-mocks.sh`
3. ✅ Start application: `./gradlew bootRun`
4. ✅ Test endpoints: Visit http://localhost:8080/swagger-ui.html
5. ✅ View mocks: Visit http://localhost:8082

## Resources

- [Smocker Documentation](https://smocker.dev/)
- [WebClient Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/web-reactive.html#webflux-client)
- [Project Reactor](https://projectreactor.io/)

