# AutoTransact — Transaction Processing & Reporting API

**Project status:** educational backend prototype built with AI assistance; not a production banking integration.

**Engineering focus:** REST API design, relational data modeling, idempotent registry imports, transaction aggregation, scheduled processing, role-based access and report generation.

AutoTransact is a Spring Boot service for automating acquiring transaction processing based on the provided technical specification.

## Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- Flyway
- PostgreSQL
- Maven

## Implemented Features

- Import registry data from MPC by API or manual JSON upload
- Deduplication by `mpc_registry_id`
- Store raw transactions in PostgreSQL
- Aggregate transactions by `DeviceCode + Currency`
- Map devices to bank accounts
- Create accounting postings automatically
- Recalculate amounts to `KGS` using exchange rates
- Build day, week, month, and custom-range reports
- Export reports to `CSV` and `PDF`
- JWT authentication with `ADMIN`, `ACCOUNTANT`, and `VIEWER` roles
- Refresh token mechanism
- UI for device-to-account binding management
- Automatic email alerts for system errors
- Enhanced PDF reports with tables and branding
- Loading spinner for better UX
- Comprehensive unit tests for core logic
- Improved error handling and transit account fallback
- Audit log for important system events
- Scheduled jobs for registry loading and report generation

## Project Structure

- `src/main/java/com/autotransact` - application source code
- `src/main/resources/db/migration` - Flyway migrations
- `docker-compose.yml` - local PostgreSQL for development
- `sample-registry.json` - sample registry payload for manual testing

## Database

The project uses PostgreSQL and Flyway migrations.

Main tables:

- `app_user`
- `devices`
- `bank_accounts`
- `device_bank_accounts`
- `currencies`
- `registries`
- `transactions`
- `postings`
- `audit_log`

## Quick Start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

### 2. Open in IntelliJ IDEA

Open the folder as a Maven project and wait until dependencies are imported.

### 3. Run the application

Start:

```text
com.autotransact.AutoTransactApplication
```

### 4. Default users

- `admin / admin123`
- `accountant / admin123`
- `viewer / admin123`

## Configuration

Main configuration file:

- `src/main/resources/application.yml`

Default database connection:

- URL: `jdbc:postgresql://localhost:5432/autotransact`
- Username: `autotransact`
- Password: `autotransact`

## Main API Endpoints

### Auth

- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`

### Registries

- `POST /api/v1/registries/import`
- `POST /api/v1/registries/fetch?date=2026-04-02`
- `GET /api/v1/registries`

### Transactions and postings

- `GET /api/v1/transactions`
- `GET /api/v1/postings`

### Dashboard

- `GET /api/v1/dashboard/overview`

### Reports

- `GET /api/v1/reports/summary?type=DAY&date=2026-04-02`
- `GET /api/v1/reports/export/csv?type=DAY&date=2026-04-02`
- `GET /api/v1/reports/export/pdf?type=DAY&date=2026-04-02`

### Reference data and audit

- `GET /api/v1/reference/devices`
- `GET /api/v1/reference/accounts`
- `GET /api/v1/audit`
- `POST /api/v1/reference/device-bindings`

## Manual Registry Import Example

Use `sample-registry.json` as request body for:

```http
POST /api/v1/registries/import
Content-Type: application/json
Authorization: Bearer <token>
```

## Build

Build the project with Maven:

```bash
mvn clean package
```

Generated artifact:

- `target/autotransact-1.0.0.jar`

Run jar:

```bash
java -jar target/autotransact-1.0.0.jar
```

## Notes

- MPC integration is implemented through a mock-friendly client so the project can run locally without external bank systems.
- The backend is ready for connecting a React frontend later.
- The jar build was successfully produced during verification in this workspace.
