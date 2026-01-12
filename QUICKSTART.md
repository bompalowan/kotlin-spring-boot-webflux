# Quick Start Guide - Downstream API Integration

## Complete Setup in 5 Minutes

### Step 1: Start Smocker (Mock API Server)

```bash
# Start Smocker with Docker Compose
cd /Users/7p100027/onboarding/reactiveweb2
docker-compose up -d smocker

# Wait a few seconds for Smocker to start
sleep 5
```

### Step 2: Initialize Mock Data

```bash
# Run the initialization script
./init-smocker-mocks.sh
```

Expected output:
```
🚀 Initializing Smocker mocks...
⏳ Waiting for Smocker to be ready...
✅ Smocker is ready!
🧹 Resetting existing mocks...
👤 Registering User API mocks...
📦 Registering Product API mocks...
❌ Registering 404 mocks...
✅ All mocks registered successfully!
```

### Step 3: Start the Spring Boot Application

```bash
# Build and run
./gradlew bootRun
```

Wait for the application to start (look for "Started Reactiveweb2ApplicationKt in X seconds")

### Step 4: Test the Endpoints

Open a new terminal and run these tests:

#### Test 1: Get User by ID
```bash
curl http://localhost:8080/api/downstream/users/1 | jq
```

Expected response:
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0123"
}
```

#### Test 2: Get All Products
```bash
curl http://localhost:8080/api/downstream/products | jq
```

#### Test 3: Get Enriched User Data
```bash
curl http://localhost:8080/api/downstream/users/1/enriched | jq
```

#### Test 4: Search Products by Category
```bash
curl "http://localhost:8080/api/downstream/products/search?category=Electronics" | jq
```

### Step 5: Explore Swagger UI

Open your browser and go to:
```
http://localhost:8080/swagger-ui.html
```

Look for these sections:
- **Downstream API Integration** - New downstream endpoints
- **Task Management** - Task CRUD operations
- **Session 1, 2, 3** - Tutorial endpoints

### Step 6: View Smocker Admin UI

Open your browser and go to:
```
http://localhost:8082
```

Here you can:
- View all registered mocks
- See request history
- Add/modify mocks
- Test different scenarios

## Available Endpoints

### Downstream API Integration

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/downstream/users` | Get all users |
| GET | `/api/downstream/users/{id}` | Get user by ID |
| GET | `/api/downstream/users/{id}/enriched` | Get enriched user data |
| GET | `/api/downstream/products` | Get all products |
| GET | `/api/downstream/products/{id}` | Get product by ID |
| GET | `/api/downstream/products/search?category={cat}` | Search products |

### Task Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

### Sessions (Tutorial)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/session1/hello` | Session 1: Hello World |
| GET | `/api/session1/greet/{name}` | Session 1: Greet by name |
| GET | `/api/session2/numbers` | Session 2: Get numbers stream |
| GET | `/api/session2/fruits` | Session 2: Get fruits |
| GET | `/api/session3/error-demo` | Session 3: Error handling |
| GET | `/api/session3/combine` | Session 3: Combine streams |

## Testing Scenarios

### Scenario 1: Successful API Call
```bash
# Call your app
curl http://localhost:8080/api/downstream/users/1

# Check Smocker received the request
curl http://localhost:8082/mocks/history | jq
```

### Scenario 2: Fallback When API Fails
```bash
# Stop Smocker
docker-compose stop smocker

# Call your app - should return fallback data
curl http://localhost:8080/api/downstream/users/1

# Restart Smocker
docker-compose start smocker
./init-smocker-mocks.sh
```

### Scenario 3: Custom Mock Response
```bash
# Add a new mock via Smocker API
curl -X POST http://localhost:8082/mocks \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "method": "GET",
      "path": "/api/users/100"
    },
    "response": {
      "status": 200,
      "headers": {"Content-Type": ["application/json"]},
      "body": "{\"id\":100,\"name\":\"Custom User\",\"email\":\"custom@example.com\",\"phone\":\"+1-555-9999\"}"
    }
  }'

# Test it
curl http://localhost:8080/api/downstream/users/100 | jq
```

## Troubleshooting

### Issue: Port already in use

```bash
# Check what's using the port
lsof -i :8180
lsof -i :8181

# Kill the process or stop Docker containers
docker-compose down
```

### Issue: Smocker not responding

```bash
# Check Smocker logs
docker-compose logs smocker

# Restart Smocker
docker-compose restart smocker
sleep 5
./init-smocker-mocks.sh
```

### Issue: Application can't connect to Smocker

```bash
# Verify Smocker is running
curl http://localhost:8180/api/users/1

# Check application configuration
cat src/main/resources/application.properties | grep downstream
```

## Stopping Everything

```bash
# Stop the Spring Boot app (Ctrl+C in the terminal where it's running)

# Stop Smocker
docker-compose down

# To remove all data
docker-compose down -v
rm -rf smocker-data data
```

## What's Next?

1. ✅ Explore the Swagger UI documentation
2. ✅ Modify mocks in Smocker Admin UI
3. ✅ Create custom integration tests
4. ✅ Add more downstream endpoints
5. ✅ Implement circuit breaker patterns
6. ✅ Add metrics and monitoring

## Documentation

- **Downstream Integration**: `DOWNSTREAM_INTEGRATION.md`
- **API Documentation**: `API_DOCUMENTATION.md`
- **Smocker Help**: `smocker-data/README.md`

## Support

For issues or questions:
1. Check the logs: `docker-compose logs smocker`
2. Review the documentation in the files above
3. Test with curl commands to isolate issues
4. Check Smocker Admin UI for request history

---

**Happy Testing! 🚀**

