# FinBankX - Secure Digital Banking Platform

## Overview

FinBankX is a secure digital banking platform that emulates core financial services with compliance-grade security, auditability, and performance.

## Milestone 1 - Foundation

This milestone implements the core authentication and user management foundation:

- User registration and login with JWT authentication
- Role-based access control (CUSTOMER, BANKER, OPS, ADMIN)
- Password policy enforcement
- Secure password storage with BCrypt
- Exception handling with correlation IDs
- Structured logging with MDC

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **Spring Data JPA**
- **PostgreSQL** (production) / H2 (testing)
- **Thymeleaf** (for future frontend)
- **SpringDoc OpenAPI** (Swagger UI) for API documentation
- **Maven**

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- PostgreSQL 12+ (for production)
- Docker (optional, for containerized PostgreSQL)

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE finbankx;
```

Or use Docker:

```bash
docker run --name finbankx-postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=finbankx -p 5432:5432 -d postgres:15
```

### 2. Configuration

Update `src/main/resources/application.yml` with your database credentials:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/finbankx
    username: your_username
    password: your_password
```

Set JWT secret (minimum 32 characters):

```yaml
jwt:
  secret: your-256-bit-secret-key-change-this-in-production-minimum-32-characters
```

Or use environment variables:

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=your-secret-key-minimum-32-characters
```

### 3. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access Swagger UI

Once the application is running, access the interactive API documentation:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Swagger UI provides:
- Interactive API testing
- Request/response examples
- JWT authentication support
- Complete API documentation

## Milestone 2 - Customers & Accounts
- Customer profile CRUD with PII encryption (email/phone/address) via JPA converters
- Account CRUD with status rules (ACTIVE/FROZEN/CLOSED) and unique accountNo/IBAN
- Ownership/ACL enforcement for CUSTOMER vs BANKER scope; 403 with correlationId on denial
- Masking of PII and account numbers in responses/logs when visibility not required
- Pagination/filtering for customers/accounts; role-aware Thymeleaf views for lists
- Audit trail for reads/writes of sensitive resources

### Milestone 2 User Stories / Tasks
- As an ADMIN, I can create/update customers with encrypted PII so stored data is protected at rest.
- As an ADMIN/BANKER, I can create accounts with unique accountNo/IBAN and set status so lifecycle rules apply.
- As a CUSTOMER, I can view my own masked profile/accounts and see unmasked only where allowed by role/ACL.
- As a BANKER, I can view/manage only assigned customers/accounts; others return 403 with correlationId.
- As any role, I can list customers/accounts with paging, sorting, and filters (type/status/date) via Thymeleaf UI.
- As OPS/ADMIN, I can view audit entries for sensitive reads/writes with actor, entity, timestamp.
- Dev Task: Implement JPA AttributeConverters for AES-GCM encryption + metadata (encryption_version, last_encrypted_on).
- Dev Task: Implement masking utilities for email/phone/accountNo and apply in DTOs/views/logging.
- Dev Task: Add ACL checks (ownership, assignments) to customer/account service methods and controllers.
- Dev Task: Add pagination/search specs and Thymeleaf pages with role-aware menus and masked fields.

## Milestone 3 - Transfers & Ledger
- Transfer lifecycle: REQUESTED -> AUTHORIZED -> POSTED with cancellation rules
- Holds/reservations during AUTHORIZED; validation of limits, funds, status, currency
- Idempotent POST /transfers with Idempotency-Key TTL; 409 on mismatched payload
- Double-entry ledger invariant per ledgerTxnId (DEBIT/CREDIT), append-only entries
- Versioning: updates before POSTED create new versions; history and revert endpoints
- Concurrency controls/locking on source account during auth/post; clear error codes
- Scheduled daily interest accrual (savings), monthly statements (CSV/XLSX)

### Milestone 3 User Stories / Tasks
- As a CUSTOMER, I can request a transfer between my accounts; system enforces status, currency, holds, and limits.
- As a BANKER/ADMIN, I can authorize or cancel an AUTHORIZED transfer with reason codes; POSTED transfers are immutable.
- As a CUSTOMER/ADMIN, I can view transfer history and revert to a prior version while not POSTED; revert creates a new version.
- As any role with access, I can view ledger entries (DEBIT/CREDIT pair) per transfer with invariant maintained.
- As a client, when I send POST /transfers with the same Idempotency-Key and payload, I get the original response; mismatched payload returns 409.
- As OPS/ADMIN, I can view audit logs for transfer state changes with actor, reason, correlationId.
- Dev Task: Implement transfer state machine with validation (limits, holds, status, funds) and audit hooks.
- Dev Task: Implement holds table and clearing logic on POSTED/cancel; compute available balance as balance - holds.
- Dev Task: Implement double-entry ledger posting with transactional invariant checks and append-only entries.
- Dev Task: Implement optimistic/pessimistic locking on source account (or DB constraint) to prevent double booking.
- Dev Task: Implement versioning store (max 10 versions), history API, and revert endpoint before POSTED.
- Dev Task: Implement idempotency store (key + request hash + response) with TTL and conflict detection.
- Dev Task: Implement scheduled jobs: daily interest accrual (banker’s rounding, system ledger account) and monthly statements (CSV/XLSX).

## Milestone 4 - ACL, Audit, Rate Limits, Reporting
- Enforce ACL/ownership on all customer/account/transfer reads & writes (CUSTOMER owns self; BANKER only assigned; ACL VIEW/UPDATE/DELETE per account).
- Audit API (ADMIN/OPS): pageable/filterable by actor/action/entity/date; include correlationId, redacted payload.
- Mask PII/account numbers in responses/logs unless role requires visibility.
- Rate limiting: CUSTOMER 30/min, BANKER 60/min, OPS/ADMIN 120/min; respond 429 with Retry-After + metrics.
- Regex search endpoint with validation (length/time limits) and optional region/branch scope.
- Reporting summaries: totals by date (users/customers/accounts/transfers), encryption summary, pending rotations, reads/updates counters, deletions history; CSV/XLSX export.
- Key rotation path: re-encrypt older encryption_version entities safely.

### Milestone 4 User Stories / Tasks
- As OPS/ADMIN, I can query audit logs with filters and see correlationId/redacted payload.
- As CUSTOMER/BANKER, I’m blocked (403) when accessing non-owned/non-assigned resources.
- As a caller, when over rate limit I receive 429 + Retry-After and see consistent error body.
- As ADMIN/OPS, I can run regex search with guarded patterns/timeouts and scoped search.
- Dev: Add rate limiter with role buckets; surface 429 with Retry-After.
- Dev: Add summaries + CSV/XLSX export endpoints; enforce paging/size limits.
- Dev: Implement key rotation job using encryption_version metadata.

## Milestone 5 - Frontend (Thymeleaf) & Exports
- Role-aware Thymeleaf UI with navbar/layout/pagination/alerts fragments; sec:authorize for gating.
- Screens:
  - Accounts list (filters: type/status), masked account numbers; link to “Create Transfer”.
  - Transfers: new transfer form with hidden Idempotency-Key; list/history with version/ledger views.
  - Admin bulk user import: CSV/XLSX upload; render per-row results; idempotent re-upload messaging.
  - Audit view (OPS/ADMIN): filters + paginated table.
  - Statements: month picker, download CSV/XLSX.
  - Regex search: pattern input + scope; render matches/validation errors.
- Exports: CSV/XLSX with standard headers, ISO-8601 timestamps, filenames reportType-yyyyMMdd-HHmmss.ext.
- UX: show 401/403/429 (with Retry-After) and masked fields as provided by backend.

### Milestone 5 User Stories / Tasks
- As CUSTOMER/BANKER, I can browse accounts and initiate transfers from the UI with masked fields.
- As ADMIN, I can bulk-import users and see per-row validation results in the UI.
- As OPS/ADMIN, I can view audit logs and regex search results in the UI with paging/sorting.
- As CUSTOMER, I can download monthly statements (CSV/XLSX) for a selected month.
- Dev: Build Thymeleaf pages + fragments; wire server-driven pagination/sort/filter to backend params.

## API Endpoints

### Authentication

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "role": "CUSTOMER",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "1234567890"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

### Using the Token

Include the JWT token in the Authorization header for protected endpoints:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### User Import (Admin Only)

#### Import Users from CSV/XLSX

Bulk import users from CSV or XLSX files. The import is idempotent - re-importing the same file will skip existing users.

**REST API:**
```http
POST /api/users/import/csv
POST /api/users/import/xlsx
Authorization: Bearer <admin-jwt-token>
Content-Type: multipart/form-data

file: <csv-or-xlsx-file>
```

**Web UI:**
- Navigate to: http://localhost:8080/web/users/import (Admin only)
- Upload a CSV or XLSX file
- View detailed import results with per-row validation

**File Format:**
- **Required Columns:** email, role, firstName, lastName
- **Optional Columns:** phone
- **Valid Roles:** CUSTOMER, BANKER, OPS, ADMIN

**Sample CSV:**
```csv
email,role,firstName,lastName,phone
user1@example.com,CUSTOMER,John,Doe,1234567890
user2@example.com,BANKER,Jane,Smith,0987654321
```

**Response:**
```json
{
  "totalRows": 2,
  "successfulRows": 2,
  "failedRows": 0,
  "results": [
    {
      "lineNumber": 2,
      "email": "user1@example.com",
      "success": true,
      "reason": "User created successfully",
      "userId": 1
    },
    {
      "lineNumber": 3,
      "email": "user2@example.com",
      "success": true,
      "reason": "User already exists (idempotent)",
      "userId": 2
    }
  ]
}
```

**Validation:**
- Rejects rows with missing required fields
- Rejects rows with invalid roles
- Rejects duplicate emails (within file or existing in database)
- Returns per-row validation report with line numbers and error reasons
- Idempotent: existing users (by email) are skipped without error

**Note:** Imported users receive a randomly generated temporary password. They should reset their password on first login.

## Password Policy

Passwords must meet the following requirements:
- Minimum 8 characters
- At least 1 uppercase letter
- At least 1 lowercase letter
- At least 1 digit
- At least 1 special character

## Roles

- **CUSTOMER**: View and manage own profile and accounts
- **BANKER**: Manage assigned customers and accounts
- **OPS**: Read-only access to audit logs and reports
- **ADMIN**: Full administrative capabilities

## Testing

Run all tests:

```bash
mvn test
```

Run with coverage:

```bash
mvn test jacoco:report
```

## Health Check

```http
GET /actuator/health
```

## Error Responses

All errors follow a consistent format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: Email must be valid",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2024-01-15T10:30:00",
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/auth/register"
}
```

## Logging

The application uses structured logging with correlation IDs. Each request gets a unique correlation ID that is:
- Generated automatically if not provided
- Included in response headers as `X-Correlation-ID`
- Available in MDC for all log statements
- Included in error responses

## Security Features

- **Stateless JWT Authentication**: No server-side session storage
- **BCrypt Password Hashing**: Strength 12 (configurable)
- **Role-Based Access Control**: Method-level security enabled
- **Correlation ID Tracking**: For audit and debugging
- **Input Validation**: Bean Validation (JSR-303)

## Development Profile

Use the `dev` profile for development:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

This enables:
- SQL query logging
- More verbose logging
- Development-friendly settings

## Next Steps (Future Milestones)

- Milestone 2: Customer and Account management with PII encryption
- Milestone 3: Transfer system with double-entry ledger
- Milestone 4: ACL, audit trail, scheduled operations
- Milestone 5: Frontend (Thymeleaf), reporting, advanced features

## License

This is an educational project for assignment purposes.




