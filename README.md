# HealthDekho - Insurance Management System

A modern, full-stack enterprise insurance management application built with Java Spring Boot and React.js, incorporating AI-powered insurance recommendations.

## 📋 Project Overview

**HealthDekho** is an insurance management system designed to modernize insurance operations by providing:

- Customer authentication and secure access
- Personalized customer dashboard with registered policies
- Insurance product discovery
- Policy registration
- Premium payment management
- AI-based insurance recommendations
- Enterprise-level security and data integrity

## 🏗️ Technology Stack

### Backend
- **Java 21** - Latest Java version
- **Spring Boot 3.5.7** - Backend framework
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database ORM
- **PostgreSQL** - Relational database
- **Spring AI** - AI-powered features
- **JWT (JSON Web Tokens)** - Stateless authentication

### Frontend
- **React.js** - UI library
- **React Router** - Navigation and routing
- **Axios** - HTTP client
- **Vite** - Build tool and dev server

## 📁 Project Structure

```
CapastoneProject/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/healthdekho/
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   ├── dto/
│       │   │   ├── exception/
│       │   │   └── HealthDekhoApplication.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── data.sql
│       └── test/
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── components/
│       │   ├── Login/
│       │   └── Dashboard/
│       ├── services/
│       ├── App.jsx
│       └── main.jsx
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- **Node.js 18+** and npm
- **PostgreSQL 12+**
- **Git**

### Backend Setup

1. **Clone the repository and navigate to backend:**
   ```bash
   cd CapastoneProject/backend
   ```

2. **Create PostgreSQL database:**
   ```sql
   CREATE DATABASE healthdekho_db;
   ```

3. **Update database configuration** (if needed):
   - Edit `src/main/resources/application.yml`
   - Update database URL, username, and password

4. **Build the backend:**
   ```bash
   mvn clean install
   ```

5. **Run the backend:**
   ```bash
   mvn spring-boot:run
   ```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory:**
   ```bash
   cd CapastoneProject/frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start development server:**
   ```bash
   npm run dev
   ```

The frontend will start on `http://localhost:3000` (or next available port)

## 🔐 Authentication

The application uses JWT (JSON Web Tokens) for stateless authentication:

- **Login Endpoint:** `POST /api/auth/login`
  ```json
  {
    "email": "rahul@example.com",
    "password": "password123"
  }
  ```

- **Response:**
  ```json
  {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "customerId": 1,
    "firstName": "Rahul",
    "lastName": "Kumar",
    "email": "rahul@example.com"
  }
  ```

### Demo Credentials

For testing, use these credentials (available in sample data):

- **Email:** rahul@example.com
- **Password:** password123

Additional test users:
- priya@example.com (password123)
- amit@example.com (password123)

## 📊 API Endpoints

### Authentication Endpoints
- `POST /api/auth/login` - Customer login
- `POST /api/auth/logout` - Customer logout

### Policy Endpoints
- `GET /api/policies/customer/{customerId}` - Get customer policies

## 🗄️ Database Schema

### Customers Table
- `customerId` (PK)
- `firstName`, `lastName`
- `email` (Unique)
- `phone`, `address`
- `password` (Hashed with BCrypt)
- `dateOfBirth`
- `createdDate`, `updatedDate`

### Products Table
- `productId` (PK)
- `productName`
- `productType`
- `description`
- `basePrice`
- `createdDate`

### Policies Table
- `policyId` (PK)
- `customerId` (FK)
- `productId` (FK)
- `policyNumber` (Unique)
- `policyName`, `policyType`
- `policyTerm`
- `startDate`, `maturityDate`
- `premiumFrequency`, `premiumAmount`
- `sumInsured`, `status`
- `createdDate`, `updatedDate`

## 🔒 Security Features

- **JWT Authentication:** Stateless token-based authentication
- **Password Hashing:** BCrypt for secure password storage
- **CORS Configuration:** Restricted to specified origins
- **Input Validation:** Bean validation on all endpoints
- **Exception Handling:** Proper HTTP status codes and error messages
- **Database Constraints:** Foreign keys and unique constraints for data integrity

## 📱 Frontend Features

### Login Component
- Email and password validation
- Error message display
- Loading state
- Responsive design

### Dashboard Component
- Customer information display
- Registered policies table
- Policy summary cards (total policies, active policies, premium, sum insured)
- Empty state message for no policies
- Logout functionality
- Loading indicators

## 🧪 Testing

### Manual Testing

1. **Login Flow:**
   - Navigate to `http://localhost:3000/login`
   - Enter demo credentials
   - Verify redirect to dashboard

2. **Dashboard Flow:**
   - Verify customer information is displayed
   - Verify policies are loaded and displayed in table format
   - Test logout functionality

3. **API Testing:**
   - Use Postman or Insomnia to test endpoints
   - Include JWT token in Authorization header: `Bearer <token>`

## 📝 Configuration

### Backend Configuration (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/healthdekho_db
    username: postgres
    password: postgres

jwt:
  secret: HealthDekhoInsuranceManagementSystemSecretKeyForJWTTokenGeneration2024
  expiration: 86400000  # 24 hours in milliseconds
```

### Frontend Configuration (`.env`)

```
VITE_API_BASE_URL=http://localhost:8080/api
```

## 🛠️ Build and Deployment

### Backend Build

```bash
mvn clean install
# JAR file will be created in backend/target/
```

### Frontend Build

```bash
npm run build
# Build files will be created in frontend/dist/
```

## 📚 Project Features (FR-1)

### Customer Authentication
- Secure login with JWT tokens
- Password validation
- Session management
- Automatic redirect on unauthorized access

### Customer Dashboard
- Personalized greeting with customer name
- Display all registered insurance policies
- Policy details including:
  - Policy number and name
  - Policy type and term
  - Start and maturity dates
  - Premium frequency and amount
  - Sum insured and status
- Empty state message when no policies registered
- Responsive table with proper formatting
- Summary cards showing policy statistics

## 🔄 Development Workflow

1. **Backend Development:**
   - Edit Java files in `backend/src/main/java/com/healthdekho/`
   - Changes are auto-detected by Spring Boot
   - API endpoints can be tested with Postman

2. **Frontend Development:**
   - Edit React files in `frontend/src/`
   - Hot reload automatically updates changes
   - Open browser DevTools for debugging

## ⚠️ Known Limitations

- Currently supports basic authentication (future versions will support OAuth)
- Database must be manually created before running backend
- Sample data includes hardcoded password hashes

## 🚧 Future Enhancements

- AI-powered insurance recommendations
- Policy discovery and registration
- Premium payment management
- Claim processing
- Payment history tracking
- Multi-language support
- Mobile app version

## 📧 Support

For issues and questions, please refer to the project documentation or create an issue in the repository.

## 📄 License

This project is part of a capstone assessment for educational purposes.

---

**Happy Coding!** 🎉
