# Policy Registration Debugging Guide

## Database Schema Overview

### 1. CUSTOMER_POLICIES Table (Policy Entity)
```
Column Name              | Type        | Nullable | Description
------------------------+-------------+----------+----------------------------------
policy_id              | BIGSERIAL   | NO       | Primary Key (Auto-generated)
policy_number          | VARCHAR(40) | NO       | Unique policy identifier
customer_id            | BIGINT      | NO       | Foreign Key to customers
product_id             | BIGINT      | NO       | Foreign Key to insurance_products
policy_start_date      | DATE        | NO       | Policy start date
policy_maturity_date   | DATE        | NO       | Policy end date
policy_term_years      | INTEGER     | NO       | Policy term in years
premium_frequency      | VARCHAR(20) | NO       | MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY
premium_amount         | DECIMAL     | NO       | Premium per installment
sum_insured            | DECIMAL     | NO       | Coverage amount
total_premium_payable  | DECIMAL     | NO       | Sum of all premiums
policy_status          | VARCHAR(20) | NO       | ACTIVE, INACTIVE, LAPSED
created_at             | TIMESTAMP   | NO       | Record creation timestamp
```

### 2. INSURANCE_PRODUCTS Table (Product Entity)
```
Column Name       | Type         | Nullable | Description
------------------+--------------+----------+----------------------------------------
product_id        | BIGSERIAL    | NO       | Primary Key (Auto-generated)
product_code      | VARCHAR(30)  | NO       | Unique product code
policy_name       | VARCHAR(150) | NO       | Friendly policy name
policy_type       | VARCHAR(50)  | NO       | Type of insurance (Life, Health, etc.)
policy_term_years | INTEGER      | NO       | Default policy term
sum_insured       | DECIMAL      | NO       | Coverage amount
premium_frequency | VARCHAR(20)  | NO       | MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY
premium_amount    | DECIMAL      | NO       | Premium per installment
min_entry_age     | INTEGER      | NO       | Minimum customer age
max_entry_age     | INTEGER      | NO       | Maximum customer age
active            | BOOLEAN      | NO       | Is product available for registration
created_at        | TIMESTAMP    | NO       | Record creation timestamp
```

### 3. CUSTOMERS Table (Customer Entity)
```
Column Name       | Type         | Nullable | Description
------------------+--------------+----------+----------------------------------------
customer_id       | BIGSERIAL    | NO       | Primary Key (Auto-generated)
email             | VARCHAR(100) | NO       | Unique email address
password_hash     | VARCHAR(255) | NO       | Encrypted password
first_name        | VARCHAR(50)  | NO       | First name
last_name         | VARCHAR(50)  | NO       | Last name
date_of_birth     | DATE         | NO       | For age validation
phone_number      | VARCHAR(20)  | YES      | Contact phone
gender            | VARCHAR(10)  | YES      | MALE, FEMALE, OTHER
address           | VARCHAR(255) | YES      | Home address
city              | VARCHAR(50)  | YES      | City
state             | VARCHAR(50)  | YES      | State
postal_code       | VARCHAR(20)  | YES      | Postal code
created_at        | TIMESTAMP    | NO       | Account creation timestamp
updated_at        | TIMESTAMP    | NO       | Last update timestamp
```

## API Request/Response Details

### Registration Request Flow

**Frontend sends to: `POST /api/policies/register`**

```json
{
  "customer_id": 1,              // Long - Required - Valid customer ID from DB
  "product_id": 2,               // Long - Required - Valid product ID from DB
  "policy_start_date": "2026-12-01"  // String (YYYY-MM-DD) - Required - Today or future date
}
```

### Backend Validations

The backend performs these checks in this order:

1. **Request Validation**
   - ✓ customer_id is not null and > 0
   - ✓ product_id is not null and > 0
   - ✓ policy_start_date is not null
   - ✓ policy_start_date is today or in the future (NOT in the past)

2. **Customer Validation**
   - ✓ Customer exists in database with given ID
   - ✓ Customer age is within product eligibility range
     - Customer age >= product.minEntryAge
     - Customer age <= product.maxEntryAge

3. **Product Validation**
   - ✓ Product exists in database with given ID
   - ✓ Product is active (active = true)

4. **Policy Validation**
   - ✓ Customer doesn't already have a policy for this product (no duplicates)
   - ✓ Policy dates are valid (maturity > start date)

5. **Premium Calculation**
   - ✓ Premium amount > 0
   - ✓ Policy term > 0
   - ✓ Premium frequency is valid

### Response on Success (HTTP 201 Created)

```json
{
  "policyId": 15,
  "policyNumber": "LI-2026-845",
  "message": "Policy registered successfully",
  "customerId": 1,
  "policyStartDate": "2026-12-01",
  "policyMaturityDate": "2031-12-01",
  "totalPremiumPayable": 120000.00,
  "numberOfInstallments": 60
}
```

### Response on Failure (HTTP 400/409)

**Case 1: Duplicate Policy**
```json
{
  "error": "Customer already owns a policy for this product. One policy per product per customer is allowed.",
  "code": "DUPLICATE_POLICY",
  "customer_id": "1",
  "product_id": "2"
}
```

**Case 2: Customer Ineligible (Age)**
```json
{
  "error": "Customer age 72 exceeds maximum eligibility age 65",
  "code": "CUSTOMER_INELIGIBLE",
  "reason": "AGE_TOO_HIGH",
  "customer_id": "1"
}
```

**Case 3: Invalid Start Date**
```json
{
  "error": "Invalid policy dates",
  "code": "INVALID_DATES",
  "field": "policyStartDate",
  "message": "Policy start date cannot be in the past"
}
```

**Case 4: Customer/Product Not Found**
```json
{
  "error": "Policy registration failed",
  "code": "CUSTOMER_NOT_FOUND",
  "message": "Customer not found with ID: 999"
}
```

## Debugging Steps

### Step 1: Check Browser Console
1. Open browser DevTools (F12)
2. Go to Console tab
3. Try to register a policy
4. Look for error messages and check the network request

### Step 2: Check Network Request
1. Open DevTools Network tab
2. Register a policy
3. Click on the `/api/policies/register` request
4. Check:
   - **Headers**: Authorization token should be present
   - **Request Payload**: Should show correct customer_id, product_id, policy_start_date
   - **Response**: Will show the error message

### Step 3: Verify Database Data
```sql
-- Check if customer exists and get details
SELECT customer_id, email, first_name, date_of_birth,
       EXTRACT(YEAR FROM AGE(date_of_birth)) as age
FROM customers
WHERE customer_id = 1;

-- Check if product exists and is active
SELECT product_id, policy_name, policy_type,
       min_entry_age, max_entry_age, active
FROM insurance_products
WHERE product_id = 2;

-- Check if customer already has this policy
SELECT * FROM customer_policies
WHERE customer_id = 1 AND product_id = 2;

-- Check all policies for a customer
SELECT policy_number, policy_start_date, policy_status
FROM customer_policies
WHERE customer_id = 1;
```

### Step 4: Check localStorage
In browser console:
```javascript
// Check if customer data is stored
console.log(JSON.parse(localStorage.getItem('customer')));

// Output should show:
{
  "customerId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1980-05-15"
}
```

### Step 5: Check Backend Logs
```bash
# Check if request reached backend
# Look for: "Received policy registration request for customer ID: X with product ID: Y"

# Check for specific errors in logs
# Look for: "Duplicate policy detected" or "Customer ineligible" etc.
```

## Common Issues & Solutions

### Issue 1: "Policy start date cannot be in the past"
**Cause:** Frontend is sending a date before today
**Solution:**
```javascript
// In RegistrationModal.jsx, check:
const startDate = new Date(formData.startDate);
console.log('Start date:', startDate);
console.log('Today:', new Date());
// Make sure the date input is set to today or later
```

### Issue 2: "Customer not found"
**Cause:** Invalid customer ID in localStorage
**Solution:**
1. Login again to refresh customer data
2. Check database: `SELECT * FROM customers WHERE customer_id = X;`

### Issue 3: "Customer already owns a policy for this product"
**Cause:** Customer has already registered for this product
**Solution:**
1. This is expected behavior - one policy per product per customer
2. Customer must choose a different product

### Issue 4: "Customer age X exceeds maximum eligibility age Y"
**Cause:** Customer is too old for the selected product
**Solution:**
1. Check customer DOB in database
2. Check product's min/max entry age
3. Select a different product that allows their age group

### Issue 5: Blank Error Message
**Cause:** No error response from backend, possible server crash
**Solution:**
1. Check backend logs for exceptions
2. Restart backend server
3. Check database connection

## Example Test Case

### Test Data Setup
```sql
-- Create test customer (age 35)
INSERT INTO customers (email, password_hash, first_name, last_name, date_of_birth)
VALUES ('test@example.com', 'hash', 'Test', 'User', '1991-01-01');
-- Note: This creates customer_id = X

-- Create test product
INSERT INTO insurance_products
(product_code, policy_name, policy_type, policy_term_years, sum_insured,
 premium_frequency, premium_amount, min_entry_age, max_entry_age, active)
VALUES ('TEST-001', 'Test Policy', 'Life', 5, 1000000, 'MONTHLY', 5000, 18, 60, true);
-- Note: This creates product_id = Y
```

### Test Registration
```json
POST /api/policies/register
{
  "customer_id": X,
  "product_id": Y,
  "policy_start_date": "2026-12-01"
}
```

### Expected Response (201 Created)
```json
{
  "policyId": 1,
  "policyNumber": "LI-2026-XXX",
  "message": "Policy registered successfully",
  "customerId": X,
  "policyStartDate": "2026-12-01",
  "policyMaturityDate": "2031-12-01",
  "totalPremiumPayable": 300000.00,
  "numberOfInstallments": 60
}
```

## Monitor Health Before Registering
```
GET /api/health/database
```
Ensure database connection is healthy before attempting registration.

