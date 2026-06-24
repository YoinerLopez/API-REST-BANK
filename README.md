# Banking Platform — Devsu Technical Assessment

Two-microservice banking management platform built with Java 17, Spring Boot 3, Apache Kafka, PostgreSQL, and Docker.

---

## Architecture

```
┌─────────────┐   customer-events (Kafka)   ┌──────────────┐
│ ms-clientes │ ─────────────────────────► │  ms-cuentas  │
│  port 8081  │                             │  port 8082   │
└──────┬──────┘                             └──────┬───────┘
       │                                           │
  postgres-clientes                          postgres-cuentas
  (clientes_db)                              (cuentas_db)
```

| Microservice | Responsibility | Base URL |
|---|---|---|
| ms-clientes | Persona & Cliente management | `http://localhost:8081/api` |
| ms-cuentas | Cuenta, Movimiento & Reports | `http://localhost:8082/api` |

---

## Prerequisites

- **Docker Desktop 4.x+** (includes Docker Engine and Compose v2)
  - Windows: download from https://www.docker.com/products/docker-desktop
  - Make sure Docker Desktop is **running** before executing any command
- No Java or Maven installation required — the build runs inside Docker

---

## Quick Start

### 1. Clone and enter the project

```bash
git clone <repo-url>
cd ProyectoDevsu
```

### 2. Build images and start all services

```bash
docker compose up --build
```

This single command:
- Builds both microservices using a multi-stage Maven + JRE image (no local Java needed)
- Starts PostgreSQL, ZooKeeper, Kafka, and both microservices in the correct dependency order
- Applies Flyway database migrations automatically on first startup

**Expected first-run time:** 8–12 minutes (Maven downloads ~300 MB of dependencies inside the container). Subsequent runs are much faster due to Docker layer caching.

### 3. Verify all services are healthy

Wait until you see log lines similar to:

```
ms-clientes  | Started MsClientesApplication in X.XXX seconds
ms-cuentas   | ms-cuentas-group: partitions assigned: [customer-events-0]
```

Then confirm with:

```bash
curl http://localhost:8081/api/actuator/health
# {"status":"UP"}

curl http://localhost:8082/api/actuator/health
# {"status":"UP"}
```

---

## Startup Order

Docker Compose enforces this dependency chain via health checks:

```
postgres-clientes ─┐
                    ├─► ms-clientes
zookeeper ─► kafka ─┤
                    └─► ms-cuentas
postgres-cuentas ──┘
```

No manual coordination is needed.

---

## Environment Variables

All variables have defaults for local development. Override them in `docker-compose.yml` or via a `.env` file if needed.

| Variable | Default | Used by |
|---|---|---|
| `DB_HOST` | `postgres-clientes` / `postgres-cuentas` | Both services |
| `DB_PORT` | `5432` | Both services |
| `DB_NAME` | `clientes_db` / `cuentas_db` | Both services |
| `DB_USER` | `devsu` | Both services |
| `DB_PASS` | `devsu` | Both services |
| `KAFKA_BOOTSTRAP_SERVERS` | `kafka:29092` | Both services |

For local development outside Docker, override `DB_HOST=localhost` and `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`.

---

## API Documentation (Swagger UI)

| Service | URL |
|---|---|
| ms-clientes | http://localhost:8081/api/swagger-ui.html |
| ms-cuentas | http://localhost:8082/api/swagger-ui.html |

---

## Endpoints

### ms-clientes — port 8081

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/clientes` | List all customers | 200 |
| GET | `/api/clientes/{clienteId}` | Get customer by clienteId | 200 |
| POST | `/api/clientes` | Create customer | 201 |
| PUT | `/api/clientes/{clienteId}` | Full update | 200 |
| PATCH | `/api/clientes/{clienteId}` | Partial update | 200 |
| DELETE | `/api/clientes/{clienteId}` | Delete customer | 204 |

**POST /api/clientes — request body:**

```json
{
  "identificacion": "1234567890",
  "clienteId": "jose-lema",
  "nombre": "José Lema",
  "genero": "Masculino",
  "edad": 35,
  "direccion": "Otavalo sn y principal",
  "telefono": "098254785",
  "contrasena": "1234",
  "estado": true
}
```

### ms-cuentas — port 8082

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/cuentas` | List all accounts | 200 |
| GET | `/api/cuentas/{numeroCuenta}` | Get account | 200 |
| POST | `/api/cuentas` | Create account | 201 |
| PUT | `/api/cuentas/{numeroCuenta}` | Full update | 200 |
| PATCH | `/api/cuentas/{numeroCuenta}` | Partial update | 200 |
| GET | `/api/movimientos` | List all transactions | 200 |
| GET | `/api/movimientos/{id}` | Get transaction | 200 |
| POST | `/api/movimientos` | Register transaction | 201 |
| PUT | `/api/movimientos/{id}` | Full update | 200 |
| PATCH | `/api/movimientos/{id}` | Partial update | 200 |
| GET | `/api/reportes` | Account statement report | 200 |

**POST /api/cuentas — request body:**

```json
{
  "numeroCuenta": "478758",
  "tipoCuenta": "Ahorro",
  "saldoInicial": 2000.00,
  "estado": true,
  "clienteId": "jose-lema"
}
```

**POST /api/movimientos — request body:**

```json
{
  "numeroCuenta": "478758",
  "tipoMovimiento": "Retiro",
  "valor": -575.00
}
```

> Positive `valor` = deposit. Negative `valor` = withdrawal.
> If the resulting balance would be negative, the API returns **HTTP 422** with body `"Saldo no disponible"`.

**GET /api/reportes — query parameters:**

```
GET /api/reportes?clienteId=jose-lema&fechaInicio=2022-02-01&fechaFin=2022-02-28
```

| Parameter | Format | Required |
|---|---|---|
| `clienteId` | String | Yes |
| `fechaInicio` | `yyyy-MM-dd` | Yes |
| `fechaFin` | `yyyy-MM-dd` | Yes |

---

## Recommended Testing Order

Follow the business dependency chain:

1. **POST** `/api/clientes` — create one or more customers
2. **GET** `/api/clientes` — confirm creation and note the `clienteId`
3. **POST** `/api/cuentas` — create accounts using the `clienteId` from step 2
4. **POST** `/api/movimientos` — register deposits (positive value) and withdrawals (negative value)
5. **POST** `/api/movimientos` with insufficient funds — expect HTTP 422
6. **GET** `/api/reportes?customerId=...&startDate=...&endDate=...` — full account statement
7. **DELETE** `/api/clientes/{clienteId}` — triggers Kafka event; ms-cuentas deactivates all linked accounts

A ready-to-use **Postman collection** (`postman_collection.json`) is included in the root of the project with all requests pre-configured.

---

## Running Tests

Tests run against an H2 in-memory database — no external services required.

```bash
# Unit tests — ms-clientes
cd ms-clientes
mvn test

# Unit tests + Karate integration tests — ms-cuentas
cd ms-cuentas
mvn test

# All tests from root
mvn test
```

---

## Local Development (without Docker for microservices)

Start only the infrastructure:

```bash
docker compose up postgres-clientes postgres-cuentas zookeeper kafka
```

Then run each microservice from your IDE or terminal:

```bash
# Terminal 1
cd ms-clientes
mvn spring-boot:run

# Terminal 2
cd ms-cuentas
mvn spring-boot:run
```

Local defaults in `application.yml` already point to `localhost` for all infrastructure.

---

## Useful Docker Commands

```bash
# Start (first time or after code changes)
docker compose up --build

# Start (no code changes, reuse existing images)
docker compose up

# Stop and remove containers (keeps volumes/data)
docker compose down

# Stop and remove containers AND database volumes (full reset)
docker compose down -v

# View logs for a specific service
docker compose logs -f ms-clientes
docker compose logs -f ms-cuentas

# Rebuild a single service image
docker compose build ms-clientes
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Messaging | Apache Kafka (Confluent 7.6.1) |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Mapping | MapStruct 1.5.5 |
| Boilerplate | Lombok 1.18.32 |
| API Docs | SpringDoc OpenAPI 3 / Swagger UI |
| Tests | JUnit 5 + Mockito, Karate DSL 1.4.1 |
| Containers | Docker + Docker Compose v2 |
