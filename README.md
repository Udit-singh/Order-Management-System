# Order Management System (Spring Boot)

This project implements the Order Management System take-home assignment.

## Features
- Create customers
- Create orders (PENDING) with items — returns immediately
- Background finalizer that converts PENDING -> CONFIRMED and computes totalValue
- Manual status update endpoint
- Soft delete support (field present)
- Flyway migrations for schema
- Docker Compose with Postgres

## Run (using Docker Compose)
1. Ensure Docker is running.
2. From project root:
```bash
docker-compose up --build
```
The app will be available at http://localhost:8080

## Endpoints
- `POST /customers` — create customer. Body: `{ "name": "...", "email": "...", "address": "..." }`
- `POST /orders` — create order. Body:
```json
{
  "customerId": 1,
  "items": [
    { "productName": "Item A", "price": 10.0, "quantity": 2 }
  ]
}
```
- `GET /orders/{id}` — get order
- `POST /orders/{id}/status?status=SHIPPED` — update status
- `GET /orders/{id}/total` — get total (only for CONFIRMED)

## Tests
Run `mvn test` (uses H2 in tests). Integration test waits for scheduled finalizer to process job.

## Notes
- The finalizer runs every 3 seconds (configurable in `OrderFinalizer`).
- Concurrency: finalizer uses PESSIMISTIC_WRITE lock on order row to avoid double finalization.
- For production, consider using a proper message queue and more robust retry/backoff.
