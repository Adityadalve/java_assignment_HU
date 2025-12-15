# FinBankX - Frontend (Thymeleaf) Usage Instructions

## Overview

FinBankX includes a complete web frontend built with **Thymeleaf** and **Bootstrap 5**. The frontend provides a user-friendly interface for all banking operations.

## Prerequisites

- Application must be running (see `RUN_INSTRUCTIONS.md`)
- Modern web browser (Chrome, Firefox, Edge, Safari)
- JavaScript enabled

## Accessing the Frontend

### 1. Start the Application

```bash
mvn spring-boot:run
```

The application will be available at: **http://localhost:8080**

### 2. Access Frontend Pages

#### Public Pages (No Login Required)
- **Login Page:** http://localhost:8080/web/login
- **Registration Page:** http://localhost:8080/web/register

#### Protected Pages (Login Required)
- **Dashboard:** http://localhost:8080/web/dashboard
- **Accounts:** http://localhost:8080/web/accounts
- **Transfers:** http://localhost:8080/web/transfers
- **Statements:** http://localhost:8080/web/statements

#### Admin/OPS Only Pages
- **Audit Log:** http://localhost:8080/web/audit
- **Regex Search:** http://localhost:8080/web/search

## Step-by-Step Usage Guide

### Step 1: Register a New User

1. Open your browser and navigate to: **http://localhost:8080/web/register**

2. Fill in the registration form:
   - **First Name:** Your first name
   - **Last Name:** Your last name
   - **Email:** Your email address
   - **Phone:** (Optional) Your phone number
   - **Password:** Must meet requirements:
     - Minimum 8 characters
     - At least 1 uppercase letter
     - At least 1 lowercase letter
     - At least 1 digit
     - At least 1 special character
   - **Role:** Select from:
     - `CUSTOMER` - Regular customer
     - `BANKER` - Bank employee
     - `OPS` - Operations staff
     - `ADMIN` - Administrator

3. Click **"Register"** button

4. You will be automatically logged in and redirected to the dashboard

### Step 2: Login (If Already Registered)

1. Navigate to: **http://localhost:8080/web/login**

2. Enter your credentials:
   - **Email:** Your registered email
   - **Password:** Your password

3. Click **"Login"** button

4. You will be redirected to the dashboard

### Step 3: Using the Dashboard

The dashboard provides quick access to all features:

- **Accounts Card:** Click to view/manage accounts
- **Transfers Card:** Click to create/view transfers
- **Statements Card:** Click to download statements
- **Audit Log Card:** (Admin/OPS only) View system audit logs
- **Search Card:** (Admin/OPS only) Search accounts and ledger entries
- **API Documentation:** Link to Swagger UI

### Step 4: Managing Accounts

#### View Accounts

1. Click **"Accounts"** in the navigation bar or dashboard
2. URL: http://localhost:8080/web/accounts
3. You'll see a paginated list of accounts you have access to
4. Use filters to search by:
   - Account Type (CHECKING, SAVINGS, etc.)
   - Account Status (ACTIVE, FROZEN, CLOSED)

#### Create New Account

1. Click **"Create Account"** button (if you have permission)
2. Fill in the form:
   - **Account Number:** Unique account identifier
   - **Type:** Select account type
   - **Status:** Select initial status
   - **Currency:** Enter currency code (e.g., USD)
   - **Customer ID:** ID of the customer who owns the account
3. Click **"Create"**
4. You'll be redirected to the accounts list

### Step 5: Managing Transfers

#### View Transfers

1. Click **"Transfers"** in the navigation bar
2. URL: http://localhost:8080/web/transfers
3. View list of your transfers

#### Create a Transfer

1. Click **"Create New Transfer"** button
2. Fill in the form:
   - **Source Account:** Select from your accounts
   - **Destination Account:** Select destination account
   - **Amount:** Enter transfer amount
   - **Currency:** Enter currency code
3. Click **"Submit Transfer"**
4. View transfer result with status and ledger transaction ID

#### View Transfer History

1. Click on a transfer from the list
2. Or navigate to: http://localhost:8080/web/transfers/{id}/history
3. View version history of the transfer

#### View Ledger Entries

1. Navigate to: http://localhost:8080/web/transfers/{id}/ledger
2. View double-entry ledger entries for the transfer

### Step 6: Viewing Statements

1. Click **"Statements"** in the navigation bar
2. URL: http://localhost:8080/web/statements
3. Select a month using the month picker
4. Click **"Load"** to view statements
5. Download statements in CSV or XLSX format

### Step 7: Audit Log (Admin/OPS Only)

1. Click **"Audit Log"** in the navigation bar
2. URL: http://localhost:8080/web/audit
3. Use filters to search:
   - **Actor ID:** Filter by user ID
   - **Action:** Filter by action type
   - **Entity Type:** Filter by entity type
   - **Start Date:** Filter from date
   - **End Date:** Filter to date
4. Click **"Filter"** to apply filters
5. View paginated audit entries

### Step 8: Regex Search (Admin/OPS Only)

1. Click **"Search"** in the navigation bar
2. URL: http://localhost:8080/web/search
3. Enter a regex pattern (max 128 characters)
4. Select scope:
   - **All:** Search accounts and ledger entries
   - **Accounts:** Search only accounts
   - **Ledger:** Search only ledger entries
5. Click **"Search"**
6. View results matching the pattern

## Navigation Bar Features

The navigation bar (top of every page) includes:

- **FinBankX Logo:** Click to go to dashboard
- **Dashboard:** Home page
- **Accounts:** View/manage accounts
- **Transfers:** View/create transfers
- **Statements:** Download statements
- **Audit Log:** (Admin/OPS) View audit logs
- **Search:** (Admin/OPS) Regex search
- **User Menu:** (When logged in)
  - Shows your email
  - Link to API Docs (Swagger UI)
  - Logout option

## Role-Based Access

### CUSTOMER Role
- ✅ View own accounts
- ✅ Create transfers from own accounts
- ✅ View own statements
- ❌ Cannot view audit logs
- ❌ Cannot use regex search

### BANKER Role
- ✅ View assigned customers' accounts
- ✅ Manage assigned customers' accounts
- ✅ View transfers for assigned customers
- ❌ Cannot view audit logs
- ❌ Cannot use regex search

### OPS Role
- ✅ View all accounts (read-only)
- ✅ View audit logs
- ✅ Use regex search
- ✅ View reports
- ❌ Cannot create accounts
- ❌ Cannot create transfers

### ADMIN Role
- ✅ Full access to all features
- ✅ Create/manage all accounts
- ✅ View audit logs
- ✅ Use regex search
- ✅ Export reports
- ✅ All administrative functions

## Authentication Flow

### How It Works

1. **Registration/Login:** When you register or login, a JWT token is stored in a secure HTTP-only cookie
2. **Automatic Authentication:** The token is automatically sent with each request
3. **Session Management:** Token expires after 60 minutes (configurable)
4. **Logout:** Clicking logout clears the cookie

### Security Features

- **HTTP-Only Cookies:** Prevents JavaScript access to tokens (XSS protection)
- **Secure Cookies:** In production, cookies are sent only over HTTPS
- **Token Expiration:** Tokens expire after configured time
- **Role-Based Access:** Pages check user roles before displaying

## Troubleshooting

### Issue: "Access Denied" or Redirected to Login

**Solution:**
- Make sure you're logged in
- Check if your token has expired (login again)
- Verify you have the required role for the page

### Issue: Can't See Certain Pages

**Solution:**
- Check your user role
- Some pages require ADMIN or OPS role
- Contact administrator to change your role

### Issue: Forms Not Submitting

**Solution:**
- Check browser console for JavaScript errors
- Ensure all required fields are filled
- Check password policy requirements
- Verify account numbers are unique

### Issue: Cookie Not Working

**Solution:**
- Ensure cookies are enabled in your browser
- Try clearing browser cookies and logging in again
- Check if you're using HTTPS in production (required for secure cookies)

## Frontend Architecture

### Technology Stack

- **Thymeleaf:** Server-side templating engine
- **Bootstrap 5:** CSS framework for responsive design
- **Spring Security:** Authentication and authorization
- **JWT:** Token-based authentication
- **Layout Dialect:** Template inheritance

### File Structure

```
src/main/resources/templates/
├── layout.html              # Main layout template
├── dashboard.html           # Dashboard page
├── auth/
│   ├── login.html          # Login page
│   └── register.html       # Registration page
├── accounts/
│   ├── list.html           # Accounts list
│   └── create.html        # Create account form
├── transfers/
│   ├── list.html           # Transfers list
│   ├── create.html         # Create transfer form
│   ├── result.html         # Transfer result
│   ├── history.html        # Transfer history
│   └── ledger.html         # Ledger entries
├── audit/
│   └── list.html           # Audit log
├── search/
│   └── regex.html          # Regex search
├── statements/
│   └── list.html           # Statements list
└── fragments/
    ├── navbar.html         # Navigation bar
    ├── alerts.html         # Alert messages
    └── pagination.html     # Pagination component
```

### Controllers

All web controllers are in: `src/main/java/com/finbankx/controller/web/`

- `WebAuthController` - Login/Register/Logout
- `WebDashboardController` - Dashboard
- `WebAccountController` - Account management
- `WebTransferController` - Transfer management
- `WebAuditController` - Audit log viewing
- `WebSearchController` - Regex search
- `WebStatementController` - Statement management

## Customization

### Changing Theme

Edit `src/main/resources/templates/layout.html`:
- Change Bootstrap CDN link to use different version
- Add custom CSS files
- Modify color scheme

### Adding New Pages

1. Create Thymeleaf template in `templates/` directory
2. Create controller method in appropriate web controller
3. Add navigation link in `fragments/navbar.html`
4. Update security config if needed

### Modifying Forms

All forms use Thymeleaf form binding:
- `th:object` - Binds to model attribute
- `th:field` - Binds to form field
- `th:errors` - Displays validation errors

## Best Practices

1. **Always logout** when done using the application
2. **Use strong passwords** that meet policy requirements
3. **Don't share your credentials** with others
4. **Check your role** if you can't access certain features
5. **Use filters** to find specific records quickly
6. **Download statements** regularly for record keeping

## Quick Reference

| Page | URL | Role Required |
|------|-----|---------------|
| Login | /web/login | None |
| Register | /web/register | None |
| Dashboard | /web/dashboard | Authenticated |
| Accounts | /web/accounts | CUSTOMER, BANKER, ADMIN |
| Transfers | /web/transfers | CUSTOMER, BANKER, ADMIN |
| Statements | /web/statements | CUSTOMER, BANKER, ADMIN |
| Audit Log | /web/audit | ADMIN, OPS |
| Search | /web/search | ADMIN, OPS |

## Next Steps

1. **Register your first user** (preferably as ADMIN)
2. **Create customers** via API or directly in database
3. **Create accounts** for customers
4. **Test transfers** between accounts
5. **Explore audit logs** to see activity tracking
6. **Try regex search** to find accounts by path patterns

For API usage, see `RUN_INSTRUCTIONS.md` or use Swagger UI at `/swagger-ui.html`

