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


