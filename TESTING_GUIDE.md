# HealthDekho - Application Testing Guide

## 🚀 Starting the Application

### Prerequisites
- Java 21
- PostgreSQL running
- Node.js 18+
- Maven 3.8+

### Step 1: Create PostgreSQL Database

```bash
psql -U postgres

# In PostgreSQL terminal:
CREATE DATABASE healthdekho_db;
\q
```

### Step 2: Start Backend (Terminal 1)

```bash
cd /voc/work/CapastoneProject/backend

# Install dependencies and run
mvn clean install
mvn spring-boot:run
```

**Expected Output:**
```
Started HealthDekhoApplication in X.XXX seconds
```

Backend will run on: `http://localhost:8080`

### Step 3: Start Frontend (Terminal 2)

```bash
cd /voc/work/CapastoneProject/frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

**Expected Output:**
```
VITE v5.x.x ready in XXX ms
Local: http://localhost:3000
```

Frontend will run on: `http://localhost:3000`

---

## 🧪 Testing the Application

### Test Credentials

| Email | Password | Policies | Status |
|-------|----------|----------|--------|
| rahul@example.com | password123 | 2 | Active |
| priya@example.com | password123 | 1 | Active |
| amit@example.com | password123 | 0 | Empty |

### Test Flow

#### 1. **Login Test** ✅
- Navigate to `http://localhost:3000`
- Enter: `rahul@example.com` / `password123`
- **Expected:** Redirect to dashboard

#### 2. **Dashboard Test** ✅
- Verify customer name displayed
- Verify customer email displayed
- Verify customer ID displayed

#### 3. **My Policies Tab** ✅
- Click "My Policies" tab
- **For Rahul:** Should see 2 policies
  - Health Shield Plus - Basic (₹5000/month)
  - Life Secure Pro - Standard (₹3000/quarterly)
- **For Priya:** Should see 1 policy
  - Motor Guardian - Comprehensive (₹2000/yearly)
- **For Amit:** Should see empty state message

#### 4. **Available Products Tab** ✅
- Click "Available Products" tab
- **For Rahul:** Should see 3 products (excludes the 2 he owns)
- **For Priya:** Should see 4 products (excludes the 1 she owns)
- **For Amit:** Should see all 5 products

#### 5. **Register Button** ✅
- Click "Register" button on any product
- Modal should open with pre-populated fields:
  - Policy number (auto-generated)
  - Policy name
  - Policy type
  - Premium frequency
  - Premium amount
  - Sum insured
  - Policy term
- Verify all fields are readable
- Click Cancel to close modal

#### 6. **Logout Test** ✅
- Click "Logout" button
- **Expected:** Redirect to login page
- Verify token cleared (try accessing dashboard directly - should redirect to login)

#### 7. **Error Handling** ✅
- Try logging in with wrong password
- **Expected:** Error message displayed
- Try logging in with invalid email format
- **Expected:** Validation error
- Try accessing dashboard URL directly without login
- **Expected:** Redirect to login

#### 8. **Responsive Design** ✅
- Open browser DevTools (F12)
- Test on mobile viewport (375px)
  - Verify table scrolls horizontally
  - Verify buttons are clickable
  - Verify text is readable
- Test on tablet viewport (768px)
  - Verify layout adapts
  - Verify tables are readable
- Test on desktop (1920px)
  - Verify full layout
  - Verify spacing is proper

---

## 📡 Backend API Testing (Postman/Curl)

### 1. Login Endpoint

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rahul@example.com",
    "password": "password123"
  }'
```

**Expected Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "customerId": 1,
  "firstName": "Rahul",
  "lastName": "Kumar",
  "email": "rahul@example.com"
}
```

### 2. Get Customer Policies

```bash
# Replace TOKEN with the token from login response
curl -X GET http://localhost:8080/api/policies/customer/1 \
  -H "Authorization: Bearer TOKEN"
```

**Expected Response (200):** Array of policies

### 3. Get Available Products

```bash
curl -X GET http://localhost:8080/api/products/available/1 \
  -H "Authorization: Bearer TOKEN"
```

**Expected Response (200):** Array of available products (excluding owned)

### 4. Get All Products

```bash
curl -X GET http://localhost:8080/api/products/all \
  -H "Authorization: Bearer TOKEN"
```

**Expected Response (200):** Array of all 5 products

### 5. Logout Endpoint

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer TOKEN"
```

**Expected Response (200):**
```json
{
  "message": "Logout successful"
}
```

---

## 🔍 Verification Checklist

### Backend ✅
- [ ] Spring Boot starts without errors
- [ ] Database connects successfully
- [ ] Sample data loads (5 products, 3 customers, 3 policies)
- [ ] All endpoints respond with correct data
- [ ] Error handling works (401 for missing token, 400 for invalid input)
- [ ] Timestamps are correct in database

### Frontend ✅
- [ ] React app loads without errors
- [ ] Login form validates email and password
- [ ] Login redirects to dashboard on success
- [ ] Dashboard displays customer info
- [ ] Tab switching works smoothly
- [ ] Policy table shows all columns correctly
- [ ] Product catalog displays only available products
- [ ] Modal opens/closes correctly
- [ ] Logout clears session and redirects to login
- [ ] Error messages display on API failures
- [ ] Application is responsive on mobile/tablet/desktop

### Integration ✅
- [ ] Frontend can communicate with backend API
- [ ] Token is attached to API requests
- [ ] 401 errors redirect to login
- [ ] Data flows correctly through the full stack
- [ ] All features work end-to-end

---

## 🐛 Troubleshooting

### Backend Won't Start
```bash
# Check if port 8080 is in use
lsof -i :8080

# Check PostgreSQL connection
psql -U postgres -d healthdekho_db -c "SELECT version();"
```

### Frontend Won't Connect to Backend
```bash
# Check if .env has correct API URL
cat frontend/.env

# Verify VITE_API_BASE_URL=http://localhost:8080/api
```

### Database Connection Error
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Verify database exists
psql -U postgres -l | grep healthdekho_db
```

### Port Already in Use
```bash
# Backend (8080)
# Change port in backend/src/main/resources/application.yml
server:
  port: 8081

# Frontend (3000)
# Vite will suggest next available port automatically
```

---

## 📊 Sample Data Overview

### Customers (3)
1. **Rahul Sharma** - rahul@gmail.com - 2 policies
2. **Priya Verma** - priya@gmail.com - 1 policy
3. **Amit Kumar** - amit@gmail.com - 0 policies (empty state)
4. **Neha Singh** - neha@gmail.com - no policies
5. **Vikas Mehta** - vikas@gmail.com - no policies

### Products (4)
1. **LIFE001** - Secure Life Plan - 10 years - ₹850/month
2. **HEALTH001** - Health Plus Plan - 5 years - ₹1200/month
3. **MOTOR001** - Motor Shield Plan - 1 year - ₹1500/month
4. **HEALTH002** - Family Health Plan - 5 years - ₹2000/month

### Policies (3)
1. **HDK-2026-1001** - Rahul - Health Plus Plan
2. **HDK-2026-1002** - Priya - Secure Life Plan
3. **HDK-2026-1003** - Amit - Motor Shield Plan

---

## ✅ Success Criteria

The application is working correctly when:
1. ✅ Both backend and frontend start without errors
2. ✅ Login works with provided credentials
3. ✅ Dashboard displays customer and policy information correctly
4. ✅ Available products are filtered correctly (excludes purchased)
5. ✅ Registration modal opens with pre-populated data
6. ✅ All API endpoints respond correctly
7. ✅ Application is fully responsive
8. ✅ Error handling works as expected
9. ✅ Logout clears session properly

---

**Last Updated:** November 2026
**Version:** FR-1 Complete
**Status:** Ready for Testing
