# Smocker Mock Configuration

This directory contains Smocker mock data and configurations.

## What is Smocker?

Smocker is a simple and efficient HTTP mock server. It's useful for:
- Mocking downstream APIs during development
- Testing integration scenarios
- Simulating various API responses and error conditions

## Ports

- **8081**: Mock API Server (where your app calls the mocked endpoints)
- **8082**: Smocker Admin UI (web interface to manage mocks)

## Access Points

- Mock Server: http://localhost:8180
- Admin UI: http://localhost:8181

## Quick Start

1. Start Smocker:
   ```bash
   docker-compose up -d smocker
   ```

2. Access the Admin UI at http://localhost:8082

3. Initialize mocks using the provided script:
   ```bash
   ./init-smocker-mocks.sh
   ```

## Mock Endpoints

The following endpoints will be available at http://localhost:8180:

### Users API
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID

### Products API
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/search?category={category}` - Search products by category

## Managing Mocks

### Via Admin UI
Visit http://localhost:8082 and use the web interface to:
- View current mocks
- Add new mocks
- Modify existing mocks
- View request history

### Via API
You can also manage mocks programmatically:

```bash
# Register a new mock
curl -X POST http://localhost:8082/mocks \
  -H "Content-Type: application/json" \
  -d @mock-config.json

# Reset all mocks
curl -X POST http://localhost:8082/reset

# Get mock history
curl http://localhost:8082/mocks/history
```

## Stopping Smocker

```bash
docker-compose down
```

## Cleanup

To remove all data:
```bash
docker-compose down -v
rm -rf smocker-data
```

