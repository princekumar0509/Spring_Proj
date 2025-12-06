# RideShare Backend - Architecture Documentation

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client (Postman/cURL)                   │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ HTTP Request
                             │ (Authorization: Bearer <JWT>)
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│                      Spring Boot Application                    │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              JwtAuthenticationFilter                       │  │
│  │  - Extracts JWT from Authorization header                 │  │
│  │  - Validates token                                         │  │
│  │  - Sets authentication context                            │  │
│  └────────────────────────┬──────────────────────────────────┘  │
│                           ↓                                      │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              SecurityConfig                                │  │
│  │  - Role-based authorization (USER/DRIVER)                 │  │
│  │  - Endpoint permissions                                    │  │
│  │  - Session management (STATELESS)                         │  │
│  └────────────────────────┬──────────────────────────────────┘  │
│                           ↓                                      │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                    Controllers                             │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │  │
│  │  │    Auth      │  │    Ride      │  │   Driver     │    │  │
│  │  │  Controller  │  │  Controller  │  │  Controller  │    │  │
│  │  │              │  │              │  │              │    │  │
│  │  │ /api/auth/*  │  │ /api/v1/*   │  │/api/v1/driver│    │  │
│  │  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘    │  │
│  └─────────┼──────────────────┼──────────────────┼──────────┘  │
│            │                  │                  │              │
│            ↓                  ↓                  ↓              │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                      Services                              │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │  │
│  │  │    Auth      │  │    Ride      │  │CustomUserDet │    │  │
│  │  │   Service    │  │   Service    │  │ailsService   │    │  │
│  │  │              │  │              │  │              │    │  │
│  │  │ - register() │  │ - create()   │  │- loadUser()  │    │  │
│  │  │ - login()    │  │ - accept()   │  │              │    │  │
│  │  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘    │  │
│  └─────────┼──────────────────┼──────────────────┼──────────┘  │
│            │                  │                  │              │
│            ↓                  ↓                  ↓              │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                    Repositories                            │  │
│  │  ┌──────────────────────┐  ┌──────────────────────┐       │  │
│  │  │   UserRepository     │  │   RideRepository     │       │  │
│  │  │  (MongoRepository)   │  │  (MongoRepository)   │       │  │
│  │  └──────────┬───────────┘  └──────────┬───────────┘       │  │
│  └─────────────┼──────────────────────────┼──────────────────┘  │
└────────────────┼──────────────────────────┼─────────────────────┘
                 │                          │
                 ↓                          ↓
        ┌────────────────────────────────────────┐
        │          MongoDB Database              │
        │  ┌──────────────┐  ┌──────────────┐   │
        │  │    users     │  │    rides     │   │
        │  │  collection  │  │  collection  │   │
        │  └──────────────┘  └──────────────┘   │
        └────────────────────────────────────────┘
```

---

## Request Flow Example: Create Ride

```
1. Client
   POST /api/v1/rides
   Header: Authorization: Bearer eyJhbG...
   Body: {"pickupLocation":"A","dropLocation":"B"}
   │
   ↓
2. JwtAuthenticationFilter
   - Extract token from header
   - Validate token using JwtUtil
   - Load user details
   - Set SecurityContext
   │
   ↓
3. SecurityConfig
   - Check if endpoint requires authentication ✓
   - Verify user has required role (ROLE_USER) ✓
   │
   ↓
4. RideController
   - Receive CreateRideRequest DTO
   - Validate request fields (@Valid)
   - Call rideService.createRide()
   │
   ↓
5. RideService
   - Get current user from SecurityContext
   - Verify user has ROLE_USER
   - Create Ride object
   - Set status = "REQUESTED"
   - Save via RideRepository
   │
   ↓
6. RideRepository
   - Save to MongoDB rides collection
   │
   ↓
7. Response
   Return Ride object as JSON
   {
     "id": "...",
     "userId": "...",
     "status": "REQUESTED",
     ...
   }
```

---

## Authentication Flow

```
┌─────────────────────┐
│   1. Register       │
│   /api/auth/register│
└──────────┬──────────┘
           │ username, password, role
           ↓
    ┌──────────────┐
    │ AuthService  │
    │ - Check if username exists
    │ - Validate role
    │ - Encode password (BCrypt)
    │ - Save to MongoDB
    │ - Generate JWT token
    └──────┬───────┘
           │
           ↓
    Return: {token, username, role}

┌─────────────────────┐
│   2. Login          │
│   /api/auth/login   │
└──────────┬──────────┘
           │ username, password
           ↓
    ┌──────────────┐
    │ AuthService  │
    │ - Authenticate via AuthenticationManager
    │ - Load user from DB
    │ - Generate JWT token
    └──────┬───────┘
           │
           ↓
    Return: {token, username, role}

┌─────────────────────┐
│ 3. Protected Request│
│ Header: Bearer token│
└──────────┬──────────┘
           │
           ↓
    ┌──────────────────────┐
    │ JwtAuthenticationFilter│
    │ - Extract & validate token
    │ - Load UserDetails
    │ - Set authentication
    └──────┬───────────┘
           │
           ↓
    Request proceeds to Controller
```

---

## Authorization Matrix

| Endpoint | PUBLIC | ROLE_USER | ROLE_DRIVER |
|----------|--------|-----------|-------------|
| POST /api/auth/register | ✓ | ✓ | ✓ |
| POST /api/auth/login | ✓ | ✓ | ✓ |
| POST /api/v1/rides | ✗ | ✓ | ✗ |
| GET /api/v1/user/rides | ✗ | ✓ | ✗ |
| GET /api/v1/driver/rides/requests | ✗ | ✗ | ✓ |
| POST /api/v1/driver/rides/{id}/accept | ✗ | ✗ | ✓ |
| POST /api/v1/rides/{id}/complete | ✗ | ✓ | ✓ |

---

## Data Flow: Ride Lifecycle

```
1. REQUESTED (Initial State)
   User creates ride
   ┌──────────────────┐
   │ status: REQUESTED│
   │ userId: "abc123" │
   │ driverId: null   │
   └────────┬─────────┘
            │
            │ Driver accepts
            ↓
2. ACCEPTED
   ┌──────────────────┐
   │ status: ACCEPTED │
   │ userId: "abc123" │
   │ driverId: "xyz789│
   └────────┬─────────┘
            │
            │ User/Driver completes
            ↓
3. COMPLETED (Final State)
   ┌──────────────────┐
   │ status: COMPLETED│
   │ userId: "abc123" │
   │ driverId: "xyz789│
   └──────────────────┘
```

---

## Exception Handling Flow

```
Controller Method
      ↓
   Try to execute
      ↓
   ┌─────────────────────┐
   │  Exception Occurs?  │
   └─────┬───────────────┘
         │
         ↓
┌────────────────────────────────────┐
│  GlobalExceptionHandler            │
├────────────────────────────────────┤
│                                    │
│ NotFoundException                  │
│   → 404 NOT_FOUND                 │
│                                    │
│ BadRequestException                │
│   → 400 BAD_REQUEST               │
│                                    │
│ MethodArgumentNotValidException    │
│   → 400 VALIDATION_ERROR          │
│                                    │
│ Generic Exception                  │
│   → 500 INTERNAL_SERVER_ERROR     │
│                                    │
└────────────┬───────────────────────┘
             │
             ↓
    Return ErrorResponse
    {
      "error": "ERROR_TYPE",
      "message": "...",
      "timestamp": "..."
    }
```

---

## Component Responsibilities

### Controllers
- Receive HTTP requests
- Validate input (DTO validation)
- Call appropriate service methods
- Return HTTP responses

### Services
- Implement business logic
- Enforce business rules
- Interact with repositories
- Manage transactions

### Repositories
- Data access layer
- CRUD operations
- Query methods
- MongoDB interaction

### DTOs (Data Transfer Objects)
- Request validation
- Data transfer between layers
- Input/output format

### Exceptions
- Custom error handling
- Consistent error responses
- Proper HTTP status codes

### Configuration
- Security setup
- JWT configuration
- Application settings

### Utilities
- JWT token operations
- Helper methods
- Shared functionality

---

## Security Layers

```
┌─────────────────────────────────────┐
│ Layer 1: JWT Validation             │
│ - Token presence                    │
│ - Token signature                   │
│ - Token expiration                  │
└──────────────┬──────────────────────┘
               ↓
┌─────────────────────────────────────┐
│ Layer 2: Authentication             │
│ - User identity verified            │
│ - UserDetails loaded                │
│ - SecurityContext set               │
└──────────────┬──────────────────────┘
               ↓
┌─────────────────────────────────────┐
│ Layer 3: Authorization              │
│ - Role check (USER/DRIVER)          │
│ - Endpoint permissions              │
│ - Resource ownership                │
└──────────────┬──────────────────────┘
               ↓
┌─────────────────────────────────────┐
│ Layer 4: Business Logic             │
│ - Additional validations            │
│ - Business rules enforcement        │
│ - State checks                      │
└─────────────────────────────────────┘
```

---

## Database Schema Relationships

```
┌─────────────────────┐
│       User          │
├─────────────────────┤
│ _id: ObjectId       │◄────┐
│ username: String    │     │
│ password: String    │     │  Referenced by
│ role: String        │     │  userId & driverId
└─────────────────────┘     │
                            │
                            │
┌─────────────────────┐     │
│       Ride          │     │
├─────────────────────┤     │
│ _id: ObjectId       │     │
│ userId: String      ├─────┘
│ driverId: String    ├─────┐
│ pickupLocation: Str │     │
│ dropLocation: String│     │
│ status: String      │     │
│ createdAt: Date     │     │
└─────────────────────┘     │
                            │
                            │
┌─────────────────────┐     │
│       User          │◄────┘
│     (Driver)        │
└─────────────────────┘
```

---

## Package Structure

```
com.example.demo/
│
├── config/                    # Configuration classes
│   ├── JwtAuthenticationFilter.java   (JWT filter)
│   └── SecurityConfig.java            (Security settings)
│
├── controller/                # REST endpoints
│   ├── AuthController.java           (Auth endpoints)
│   ├── RideController.java           (User endpoints)
│   └── DriverController.java         (Driver endpoints)
│
├── dto/                       # Data Transfer Objects
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── CreateRideRequest.java
│   └── AuthResponse.java
│
├── exception/                 # Error handling
│   ├── GlobalExceptionHandler.java
│   ├── NotFoundException.java
│   ├── BadRequestException.java
│   └── ErrorResponse.java
│
├── model/                     # Database entities
│   ├── User.java
│   └── Ride.java
│
├── repository/                # Data access layer
│   ├── UserRepository.java
│   └── RideRepository.java
│
├── service/                   # Business logic
│   ├── AuthService.java
│   ├── RideService.java
│   └── CustomUserDetailsService.java
│
├── util/                      # Utilities
│   └── JwtUtil.java
│
└── DemoApplication.java       # Main application class
```

---

## Technology Stack Integration

```
                 ┌─────────────────┐
                 │  Spring Boot    │
                 │   (Framework)   │
                 └────────┬────────┘
                          │
         ┌────────────────┼────────────────┐
         │                │                │
         ↓                ↓                ↓
┌────────────────┐ ┌──────────────┐ ┌──────────────┐
│ Spring Data    │ │   Spring     │ │   Lombok     │
│   MongoDB      │ │   Security   │ │              │
└────────┬───────┘ └──────┬───────┘ └──────────────┘
         │                │
         ↓                ↓
┌────────────────┐ ┌──────────────┐
│   MongoDB      │ │     JWT      │
│   Database     │ │   (jjwt)     │
└────────────────┘ └──────────────┘
         │                │
         └────────┬───────┘
                  │
         ┌────────▼───────┐
         │   Validation   │
         │   (Jakarta)    │
         └────────────────┘
```

---

## Summary

This architecture follows:

✓ **Clean Architecture** - Separation of concerns
✓ **MVC Pattern** - Model-View-Controller
✓ **Repository Pattern** - Data access abstraction
✓ **DTO Pattern** - Data transfer between layers
✓ **Dependency Injection** - Loose coupling
✓ **REST Principles** - Stateless, resource-based
✓ **JWT Authentication** - Secure, stateless auth
✓ **Role-Based Access Control** - Fine-grained permissions
✓ **Global Exception Handling** - Consistent error responses
✓ **Input Validation** - Data integrity

The architecture is scalable, maintainable, and follows Spring Boot best practices.
