# HealthDekho - Quick Setup Guide

## ⚡ Quick Start (5 Minutes)

### Step 1: Prepare PostgreSQL Database

```sql
-- Connect to PostgreSQL and create the database
CREATE DATABASE healthdekho_db;
```

If you don't have PostgreSQL installed:
- **Windows**: Download from [postgresql.org](https://www.postgresql.org/download/windows/)
- **Mac**: `brew install postgresql`
- **Linux**: `sudo apt-get install postgresql`

### Step 2: Start PostgreSQL Service

```bash
# Windows
# Start PostgreSQL service from Services or use:
pg_ctl -D "C:\Program Files\PostgreSQL\15\data" start

# Mac
brew services start postgresql

# Linux
sudo systemctl start postgresql
```

### Step 3: Backend Setup (Java/Spring Boot)

```bash
# Navigate to backend
cd /voc/work/CapastoneProject/backend

# Build the project (downloads dependencies - may take 2-3 minutes first time)
mvn clean install

# Run the application
mvn spring-boot:run
```

**Expected Output:**
```
Started HealthDekhoApplication in X.XXX seconds
```

Backend will be available at: `http://localhost:8080`

### Step 4: Frontend Setup (React)

**In a new terminal:**

```bash
# Navigate to frontend
cd /voc/work/CapastoneProject/frontend

# Install dependencies (may take 1-2 minutes first time)
npm install

# Start development server
npm run dev
```

**Expected Output:**
```
  VITE v5.x.x  ready in XXX ms

  ➜  Local:   http://localhost:3000
  ➜  Press h to show help
```

Frontend will be available at: `http://localhost:3000`

### Step 5: Test the Application

1. **Open browser and navigate to:** `http://localhost:3000`

2. **Login with demo credentials:**
   - **Email:** `rahul@example.com`
   - **Password:** `password123`

3. **Expected Results:**
   - Login succeeds
   - Redirected to dashboard
   - Customer information displayed (Rahul Kumar)
   - Two policies displayed in table:
     - Health Shield Plus - Basic
     - Life Secure Pro - Standard

## 🧪 Testing Other Accounts

| Email | Password | Policies |
|-------|----------|----------|
| rahul@example.com | password123 | 2 (Health, Life) |
| priya@example.com | password123 | 1 (Motor) |
| amit@example.com | password123 | 0 (None - tests empty state) |

## 📋 Troubleshooting

### Backend Issues

**Problem:** PostgreSQL connection refused
```
ERROR 2003 (HY000): Can't connect to MySQL server
```
**Solution:**
- Ensure PostgreSQL is running
- Check database credentials in `backend/src/main/resources/application.yml`
- Verify database `healthdekho_db` exists

**Problem:** Port 8080 already in use
```
Address already in use: bind
```
**Solution:**
- Change port in `application.yml`:
  ```yaml
  server:
    port: 8081  # or any free port
  ```
- Then update frontend `.env` to match

**Problem:** Maven dependencies not downloading
```
[ERROR] Failed to execute goal on project
```
**Solution:**
```bash
# Clear Maven cache and retry
mvn clean install -U
```

### Frontend Issues

**Problem:** Port 3000 already in use
```
Port 3000 is already in use. Would you like to use 3001?
```
**Solution:** Just press `y` to use the next available port

**Problem:** Cannot connect to backend
```
Cannot POST /api/auth/login 404 (Not Found)
```
**Solution:**
- Verify backend is running on port 8080
- Check `.env` file has correct API URL:
  ```
  VITE_API_BASE_URL=http://localhost:8080/api
  ```
- Clear browser cache (Ctrl+Shift+Delete)

**Problem:** Module not found errors
```
Module not found: Can't resolve 'react-router-dom'
```
**Solution:**
```bash
npm install
# or
npm install --legacy-peer-deps
```

## 🔄 Development Mode

### Auto-reload Enabled

Both backend and frontend support hot reload:

**Backend:**
- Edit Java files → Spring Boot auto-compiles
- API changes take effect immediately

**Frontend:**
- Edit React files → Vite auto-refreshes
- CSS changes reflect instantly

## 🛑 Stopping Services

```bash
# Stop frontend (in frontend terminal)
Ctrl + C

# Stop backend (in backend terminal)
Ctrl + C
```

## 🏗️ Project Architecture

```
Request Flow:
Client Browser → React App (3000)
              ↓
         Login Form
              ↓
         API Request → Backend Spring Boot (8080)
              ↓
         JWT Auth → Database (PostgreSQL)
              ↓
         Return Policies ← JSON Response
              ↓
         Display Dashboard
```

## 📊 Database Schema

**Automatically created by Hibernate:**
- `customers` - User accounts
- `products` - Insurance products
- `policies` - Customer policies

**Sample Data:**
- 3 customers (rahul, priya, amit)
- 5 products (health, life, motor, home, travel)
- 3 policies (distributed among customers)

## 🔐 Security Features

- **JWT Tokens:** Valid for 24 hours
- **CORS:** Restricted to localhost:3000 and localhost:5173
- **Password Hashing:** BCrypt encryption
- **Protected Routes:** Automatic redirect if not logged in

## 📝 API Endpoints

### Authentication
```
POST /api/auth/login
  Request: { "email": "...", "password": "..." }
  Response: { "token": "...", "customerId": 1, "firstName": "..." }

POST /api/auth/logout
  Headers: { "Authorization": "Bearer <token>" }
  Response: { "message": "Logout successful" }
```

### Policies
```
GET /api/policies/customer/{customerId}
  Headers: { "Authorization": "Bearer <token>" }
  Response: [ { "policyId": 1, "policyNumber": "...", ... } ]
```

## 🎯 Next Steps

After successful setup, FR-1 is complete with:
✅ Customer Authentication with JWT
✅ Secure Login Interface
✅ Customer Dashboard
✅ Policy Display with All Required Fields
✅ Empty State Handling

Ready for:
- FR-2: Policy Discovery and Product Catalog
- FR-3: AI-Powered Recommendations
- FR-4: Policy Registration
- FR-5: Premium Payment Management

---

**Happy Testing!** 🎉
