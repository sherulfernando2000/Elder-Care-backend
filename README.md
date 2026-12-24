# Eldercare Backend

> **University Research Project** – Cloud-based elderly healthcare platform.
> A testbed for comparing Kubernetes autoscaling methods.
> Uses **synthetic data only** – no real patient data.

---

## Table of Contents

1. [Architecture](#architecture)
2. [Quick Start – Local](#quick-start--local)
3. [Quick Start – Docker Compose](#quick-start--docker-compose)
4. [Quick Start – Kubernetes](#quick-start--kubernetes)
5. [Testing with Postman](#testing-with-postman)
6. [Default Test Accounts](#default-test-accounts)
7. [API Reference](#api-reference)
8. [Metrics & Observability](#metrics--observability)
9. [Load Test Endpoint](#load-test-endpoint)
10. [Running Tests](#running-tests)
11. [Project Structure](#project-structure)

---

## Architecture

```
┌────────────────────────────────────────────────────┐
│               Eldercare Backend (Spring Boot 3.x)   │
│                                                      │
│  packages (layered):                                 │
│  controller │ service │ repository │ model │ dto     │
│  config │ security │ exception │ seed                │
│                                                      │
│  layers:  Controller → Service → Repository          │
│  security: JWT (stateless), role-based @PreAuthorize │
│  metrics:  Micrometer + Prometheus + custom counters │
└────────────────────────────────────────────────────┘
          │
          ▼
   PostgreSQL (Flyway migrations)
```

**Roles:** `SENIOR` · `CAREGIVER` · `PHARMACY` · `ADMIN`

---

## Quick Start – Local

### Prerequisites
- Java 21
- Maven 3.9+ (or use the included `./mvnw`)
- PostgreSQL 15+

### 1. Create the database

```sql
CREATE DATABASE eldercare;
CREATE USER eldercare WITH PASSWORD 'eldercare';
GRANT ALL PRIVILEGES ON DATABASE eldercare TO eldercare;
```

### 2. Run the application

```bash
cd backend

# Run normally
mvn spring-boot:run

# Or run with synthetic data seeder enabled (creates 200 synthetic users + sample data on first boot)
mvn spring-boot:run -Dspring-boot.run.profiles=seed
```

### 3. Verify

```
GET  http://localhost:8080/actuator/health/liveness
GET  http://localhost:8080/actuator/prometheus
```

---

## Quick Start – Docker Compose

```bash
cd backend

# Build and start both services (Postgres + Backend)
docker compose up --build

# Or start and seed 200 synthetic users on first startup
SPRING_PROFILES_ACTIVE=seed docker compose up --build
```

**Verify:**

```bash
curl http://localhost:8080/actuator/health/liveness
curl -s http://localhost:8080/actuator/prometheus | grep eldercare
```

---

## Quick Start – Kubernetes

> Prerequisites: `kubectl` configured, a running cluster (minikube, kind, or cloud).

### 1. Build and push the Docker image

```bash
# Using minikube's Docker daemon (no registry needed)
eval $(minikube docker-env)
docker build -t eldercare-backend:latest .
```

### 2. Apply manifests

```bash
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```

> **Note:** You need a PostgreSQL instance reachable as `postgres-service:5432` inside the cluster,
> or update `DB_URL` in `k8s/configmap.yaml` to point to your DB.

### 3. Verify

```bash
kubectl get pods -l app=eldercare-backend
kubectl logs -l app=eldercare-backend --tail=50

# Port-forward for local access
kubectl port-forward svc/eldercare-backend-service 8080:80
curl http://localhost:8080/actuator/health/readiness
```

### 4. HPA (not included – add your own for the research)

```bash
# Example: CPU-based HPA
kubectl autoscale deployment eldercare-backend \
  --cpu-percent=50 --min=2 --max=10
```

---

## Testing with Postman

Import both files from `postman/` into Postman:
1. `postman/Eldercare-Backend.postman_collection.json`
2. `postman/Eldercare-Local.postman_environment.json`

Select **Eldercare Local** as your active environment in the top-right dropdown, then:
1. Run **Auth -> Login (Seeded SENIOR)** (or **Register User**). The test script automatically saves the JWT into `{{token}}`.
2. Run **Users -> Get My Profile** and **Users -> List Caregivers** to save `{{userId}}` and `{{caregiverId}}`.
3. Run requests in folders **1. Medicine Reminders** through **5. Notifications**, **Load Test**, and **Actuator & Metrics**.
4. To test role-restricted endpoints (e.g., updating pharmacy status or listing all emergencies), run the corresponding login request (**PHARMACY**, **CAREGIVER**, or **ADMIN**) to switch `{{token}}`.

---

## Default Test Accounts

Activated by running with the `seed` Spring profile.

| Username        | Role      | Password      |
|-----------------|-----------|---------------|
| `senior.test`   | SENIOR    | `Password123!` |
| `caregiver.test`| CAREGIVER | `Password123!` |
| `pharmacy.test` | PHARMACY  | `Password123!` |
| `admin.test`    | ADMIN     | `Password123!` |

---

## API Reference

All endpoints return JSON. Protected endpoints require `Authorization: Bearer <token>`.

### Auth

| Method | Path                  | Auth | Description          |
|--------|-----------------------|------|----------------------|
| POST   | `/api/auth/register`  | ❌   | Register new user     |
| POST   | `/api/auth/login`     | ❌   | Login, receive JWT    |

### Reminders (Function 1)

| Method | Path                          | Roles           |
|--------|-------------------------------|-----------------|
| POST   | `/api/reminders`              | Any             |
| GET    | `/api/reminders`              | Any (own)       |
| GET    | `/api/reminders/user/{id}`    | CAREGIVER/ADMIN |
| PATCH  | `/api/reminders/{id}/taken`   | Any             |

### Pharmacy Requests (Function 2)

| Method | Path                                | Roles           |
|--------|-------------------------------------|-----------------|
| POST   | `/api/pharmacy`                     | Any             |
| GET    | `/api/pharmacy/mine`                | Any (own)       |
| GET    | `/api/pharmacy`                     | PHARMACY/ADMIN  |
| PATCH  | `/api/pharmacy/{id}/status?status=` | PHARMACY/ADMIN  |

### Caregiver Bookings (Function 3)

| Method | Path                       | Roles           |
|--------|----------------------------|-----------------|
| POST   | `/api/bookings`            | Any             |
| GET    | `/api/bookings/mine`       | Any (own)       |
| GET    | `/api/bookings`            | CAREGIVER/ADMIN |
| PATCH  | `/api/bookings/{id}/cancel`| Any             |

### Emergency (Function 4 – fast path)

| Method | Path                               | Roles           |
|--------|------------------------------------|-----------------|
| POST   | `/api/emergency`                   | Any             |
| GET    | `/api/emergency/mine`              | Any (own)       |
| GET    | `/api/emergency`                   | ADMIN/CAREGIVER |
| PATCH  | `/api/emergency/{id}/status?status=`| ADMIN/CAREGIVER|

### Notifications (Function 5)

| Method | Path                          | Roles |
|--------|-------------------------------|-------|
| POST   | `/api/notifications`          | ADMIN |
| GET    | `/api/notifications`          | Any (own) |
| PATCH  | `/api/notifications/{id}/read`| Any   |

### Users

| Method | Path                   | Roles |
|--------|------------------------|-------|
| GET    | `/api/users/me`        | Any   |
| GET    | `/api/users/caregivers`| Any   |
| GET    | `/api/users`           | ADMIN |
| GET    | `/api/users/{id}`      | ADMIN |
| DELETE | `/api/users/{id}`      | ADMIN |

---

## Metrics & Observability

| Endpoint                        | Purpose                              |
|---------------------------------|--------------------------------------|
| `/actuator/health/liveness`     | Kubernetes liveness probe            |
| `/actuator/health/readiness`    | Kubernetes readiness probe           |
| `/actuator/prometheus`          | Prometheus scrape endpoint           |
| `/actuator/metrics`             | All registered metrics               |

### Key custom metrics

| Metric                      | Tags              | Description                        |
|-----------------------------|-------------------|------------------------------------|
| `eldercare_requests_total`  | `function=...`    | Requests per feature group         |
| `eldercare_load_cpu_calls_total` | –            | Load endpoint call count           |
| `http_server_requests_seconds_*` | –            | Spring HTTP histogram (p50/p95/p99)|
| `jvm_memory_used_bytes`     | `area`, `id`      | Heap and non-heap memory           |
| `process_cpu_usage`         | –                 | JVM CPU usage (HPA source)         |

### Prometheus query examples

```promql
# p95 latency per URI
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[1m]))

# Requests per function tag
rate(eldercare_requests_total[1m])

# CPU usage
process_cpu_usage{application="eldercare-backend"}
```

---

## Load Test Endpoint

```
GET /api/load/cpu?ms=50
```

- Burns CPU for approximately `ms` milliseconds (clamped 1–10000).
- Returns `{ requestedMs, actualMs, dummy }` to prevent JIT dead-code elimination.
- Toggle with `LOAD_ENABLED=false` to disable in production.
- Designed for use with **k6** to trigger CPU-based HPA.

**k6 snippet:**

```js
import http from 'k6/http';
import { check } from 'k6';

export const options = { vus: 50, duration: '2m' };

export default function () {
  const token = __ENV.TOKEN;
  const res = http.get('http://localhost:8080/api/load/cpu?ms=100', {
    headers: { Authorization: `Bearer ${token}` },
  });
  check(res, { 'status 200': (r) => r.status === 200 });
}
```

---

## Running Tests

```bash
# Unit tests only (fast, no DB)
mvn test -Dtest="*ServiceTest"

# All tests including Testcontainers integration test
# (requires Docker running)
mvn verify
```

---

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/esu/eldercare/
│   │   │   ├── ElderCareApplication.java
│   │   │   ├── controller/     # REST controllers (Auth, Reminder, Pharmacy, Booking, Emergency, Notification, User, Load)
│   │   │   ├── service/        # Business logic & Micrometer counters
│   │   │   ├── repository/     # Spring Data JPA repositories
│   │   │   ├── model/          # JPA entities & domain enums
│   │   │   ├── dto/            # Request/response DTOs
│   │   │   ├── config/         # Security, Metrics config
│   │   │   ├── security/       # JwtService, JwtAuthFilter
│   │   │   ├── exception/      # Global error handler
│   │   │   └── seed/           # Synthetic data seeder
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-seed.yml
│   │       └── db/migration/
│   │           └── V1__init_schema.sql
│   └── test/
│       └── java/com/esu/eldercare/
│           ├── AuthIntegrationTest.java  (Testcontainers)
│           └── service/
│               ├── AuthServiceTest.java
│               ├── BookingServiceTest.java
│               ├── EmergencyServiceTest.java
│               ├── NotificationServiceTest.java
│               ├── PharmacyServiceTest.java
│               └── ReminderServiceTest.java
├── k8s/
│   ├── configmap.yaml
│   ├── deployment.yaml
│   ├── secret.yaml
│   └── service.yaml
├── postman/
│   ├── Eldercare-Backend.postman_collection.json
│   └── Eldercare-Local.postman_environment.json
├── .github/workflows/ci.yml
├── docker-compose.yml
├── Dockerfile
├── eldercare-api.http
├── pom.xml
└── README.md
```
