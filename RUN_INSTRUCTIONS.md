# FinBankX - Running and Usage Instructions

## Prerequisites

1. **Java 21** - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/#java21) or [OpenJDK](https://adoptium.net/)
2. **Maven 3.8+** - Download from [Apache Maven](https://maven.apache.org/download.cgi)
3. **PostgreSQL 12+** - Download from [PostgreSQL](https://www.postgresql.org/download/)
4. **Git** (optional, for cloning)

## Step 1: Database Setup

1. **Install PostgreSQL** if not already installed
2. **Create the database:**
   ```sql
   CREATE DATABASE finbankx;
   ```

3. **Create a user** (optional, or use default postgres user):
   ```sql
   CREATE USER finbankx_user WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE finbankx TO finbankx_user;
   ```

## Step 2: Configure Application

1. **Open** `src/main/resources/application.yml`

2. **Update database connection** (if needed):
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/finbankx
       username: postgres  # Change if using different user
       password: 997542    # Change to your PostgreSQL password
   ```

3. **Set JWT Secret** (IMPORTANT for production):
   ```yaml
   jwt:
     secret: your-256-bit-secret-key-change-this-in-production-minimum-32-characters
   ```
   Generate a secure secret:
   ```bash
   # On Linux/Mac
   openssl rand -base64 32
   
   # On Windows PowerShell
   -join ((48..57) + (65..90) + (97..122) | Get-Random -Count 32 | % {[char]$_})
   ```

4. **Set Encryption Secret** (for PII encryption):
   ```yaml
   encryption:
     secret: change-this-secret-in-production-32chars-minimum
   ```

## Step 3: Build the Application

Open terminal/command prompt in the project directory:

```bash
# Clean and compile
mvn clean compile

# Or build the JAR file
mvn clean package -DskipTests
```

## Step 4: Run the Application

### Option A: Using Maven
```bash
mvn spring-boot:run
```

### Option B: Using the JAR file
```bash
# First build the JAR
mvn clean package -DskipTests

# Then run it
java -jar target/finbankx-1.0.0.jar
```

### Option C: Using IDE
- Open the project in IntelliJ IDEA or Eclipse
- Run `FinBankXApplication.java` as a Java application

The application will start on **http://localhost:8080**

## Step 5: Using the Application

### A. Swagger UI - Interactive API Documentation

**Swagger UI is now included!** Access the interactive API documentation at:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

**Features:**
- Browse all available endpoints
- See request/response schemas
- Test APIs directly from the browser
- Authenticate using JWT tokens
- Download OpenAPI specification

**To use Swagger UI:**
1. Start the application
2. Open http://localhost:8080/swagger-ui.html in your browser
3. Click "Authorize" button (top right)
4. Enter your JWT token: `Bearer <your-token>`
5. Click "Authorize" and "Close"
6. Now you can test all protected endpoints!

### B. Web Frontend (Thymeleaf)

**The application includes a complete web frontend!** Access it at:

- **Login:** http://localhost:8080/web/login
- **Register:** http://localhost:8080/web/register
- **Dashboard:** http://localhost:8080/web/dashboard (after login)

**Frontend Features:**
- User-friendly web interface
- Account management
- Transfer creation and viewing
- Statement downloads
- Audit log viewing (Admin/OPS)
- Regex search (Admin/OPS)
- Responsive Bootstrap design

**For detailed frontend instructions, see `FRONTEND_INSTRUCTIONS.md`**

### C. REST API Endpoints

#### 1. Register a New User
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "SecurePass123!@#",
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
  "userId": 1,
  "email": "customer@example.com",
  "role": "CUSTOMER"
}
```

#### 2. Login
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "SecurePass123!@#"
}
```

**Response:** Same as registration (includes JWT token)

#### 3. Create a Customer (requires authentication)
```bash
POST http://localhost:8080/api/customers
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "email": "customer1@example.com",
  "phone": "9876543210",
  "address": "123 Main St, City, State",
  "firstName": "Jane",
  "lastName": "Smith"
}
```

#### 4. Create an Account (requires authentication)
```bash
POST http://localhost:8080/api/accounts
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "accountNo": "ACC001",
  "type": "CHECKING",
  "status": "ACTIVE",
  "currency": "USD",
  "customerId": 1
}
```

#### 5. Create a Transfer (requires authentication)
```bash
POST http://localhost:8080/api/transfers
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "sourceAccountId": 1,
  "destinationAccountId": 2,
  "amount": 100.00,
  "currency": "USD",
  "idempotencyKey": "unique-key-12345"
}
```

#### 6. View Audit Log (Admin/OPS only)
```bash
GET http://localhost:8080/api/audit?page=0&size=20&actorId=1&action=ACCOUNT_CREATE
Authorization: Bearer <admin-jwt-token>
```

#### 7. Get Report Summary (Admin only)
```bash
GET http://localhost:8080/api/reports/summary?date=2024-12-15
Authorization: Bearer <admin-jwt-token>
```

#### 8. Export Report (Admin only)
```bash
# CSV Export
GET http://localhost:8080/api/reports/summary/export/csv?date=2024-12-15
Authorization: Bearer <admin-jwt-token>

# XLSX Export
GET http://localhost:8080/api/reports/summary/export/xlsx?date=2024-12-15
Authorization: Bearer <admin-jwt-token>
```

#### 9. Regex Search (Admin/OPS only)
```bash
GET http://localhost:8080/api/search/regex?pattern=/default/.*&scope=all
Authorization: Bearer <admin-jwt-token>
```

### B. Web UI Pages

Once the application is running, access these pages in your browser:

1. **Accounts List:** http://localhost:8080/web/accounts
2. **Create Account:** http://localhost:8080/web/accounts/create
3. **Transfers List:** http://localhost:8080/web/transfers
4. **Create Transfer:** http://localhost:8080/web/transfers/create
5. **Audit Log:** http://localhost:8080/web/audit (Admin/OPS only)
6. **Regex Search:** http://localhost:8080/web/search (Admin/OPS only)
7. **Statements:** http://localhost:8080/web/statements

**Note:** You need to be logged in to access these pages. The UI uses JWT authentication.

### C. Using cURL Examples

#### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123!@#",
    "role": "CUSTOMER",
    "firstName": "Test",
    "lastName": "User"
  }'
```

#### Login and Save Token
```bash
# Save token to variable (Linux/Mac)
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Test123!@#"}' \
  | jq -r '.token')

# Use token for authenticated requests
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer $TOKEN"
```

#### Windows PowerShell
```powershell
# Login
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
  -Method POST -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"Test123!@#"}'

$token = $response.token

# Use token
Invoke-RestMethod -Uri "http://localhost:8080/api/accounts" `
  -Headers @{Authorization="Bearer $token"}
```

## Step 6: User Roles and Permissions

### Available Roles:
- **CUSTOMER**: Can manage own accounts and transfers
- **BANKER**: Can manage assigned customers' accounts
- **OPS**: Can view audit logs, run reports, use regex search
- **ADMIN**: Full access to all features

### Role-Based Access:
- Customers can only access their own accounts
- Bankers can access accounts of assigned customers
- OPS and ADMIN can access audit logs and reports
- Only ADMIN can export reports

## Step 7: Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthServiceTest
```

### Run with Coverage
```bash
mvn test jacoco:report
```

## Step 8: Health Check

Check if the application is running:
```bash
GET http://localhost:8080/actuator/health
```

Response:
```json
{
  "status": "UP"
}
```

## Troubleshooting

### Issue: Database Connection Failed
- **Solution:** Check PostgreSQL is running and credentials in `application.yml` are correct
- Verify database exists: `psql -U postgres -l`

### Issue: Port 8080 Already in Use
- **Solution:** Change port in `application.yml`:
  ```yaml
  server:
    port: 8081
  ```

### Issue: JWT Token Invalid
- **Solution:** Make sure you're using the token from login response
- Tokens expire after 60 minutes (configurable in `application.yml`)

### Issue: Access Denied (403)
- **Solution:** Check user role has required permissions
- Admin endpoints require ADMIN role
- OPS endpoints require OPS or ADMIN role

### Issue: Application Won't Start
- **Solution:** Check logs in `logs/finbankx.log`
- Verify Java 21 is installed: `java -version`
- Verify Maven is installed: `mvn -version`

## Development Tips

1. **View Logs:** Check `logs/finbankx.log` for application logs
2. **Database Schema:** Hibernate auto-creates tables on first run (set `ddl-auto: update`)
3. **Reset Database:** Drop and recreate database to start fresh
4. **Test Data:** Use the API to create test users, customers, and accounts

## Production Deployment

Before deploying to production:

1. **Change all default secrets** in `application.yml`
2. **Use environment variables** for sensitive data:
   ```yaml
   spring:
     datasource:
       password: ${DB_PASSWORD}
   jwt:
     secret: ${JWT_SECRET}
   ```
3. **Set `ddl-auto: validate`** instead of `update`
4. **Enable HTTPS**
5. **Configure proper logging** levels
6. **Set up monitoring** and alerts

## Quick Start Script

Create a file `start.sh` (Linux/Mac) or `start.bat` (Windows):

**start.sh:**
```bash
#!/bin/bash
echo "Starting FinBankX..."
mvn spring-boot:run
```

**start.bat:**
```batch
@echo off
echo Starting FinBankX...
mvn spring-boot:run
```

Run it:
```bash
# Linux/Mac
chmod +x start.sh
./start.sh

# Windows
start.bat
```

## Next Steps

1. Create your first admin user via API
2. Create customers and accounts
3. Test transfers between accounts
4. Explore the audit logs
5. Try the reporting features
6. Test the regex search functionality

For more details, see the main `README.md` file.

