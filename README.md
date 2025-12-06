# RideShare Backend - Spring Boot Application

A complete ride-sharing backend API built with Spring Boot, MongoDB, and JWT Authentication.

## Features

- User Registration and Login with JWT Authentication
- Role-based Access Control (USER and DRIVER)
- Request, Accept, and Complete Rides
- Input Validation
- Global Exception Handling
- Clean Architecture (Controller → Service → Repository)

## Technology Stack

- **Spring Boot 4.0.0**
- **MongoDB** - Database
- **Spring Security** - Authentication & Authorization
- **JWT** - Token-based authentication
- **Lombok** - Reduce boilerplate code
- **Jakarta Validation** - Input validation

## Prerequisites

- Java 17 or higher
- MongoDB installed and running on `localhost:27017`
- Gradle (or use the included Gradle wrapper)

## Setup Instructions

1. **Clone the repository**
   ```bash
   cd "/home/prince-kumar/Downloads/demo (2)/demo"
   ```

2. **Start MongoDB**
   ```bash
   sudo systemctl start mongodb
   # OR
   mongod
   ```

3. **Configure application.properties** (already configured)
   - MongoDB URI: `mongodb://localhost:27017/rideshare`
   - Server Port: `8081`
   - JWT Secret and Expiration configured

4. **Build the project**
   ```bash
   ./gradlew build
   ```

5. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

The application will start on `http://localhost:8081`

## Project Structure

```
src/main/java/com/example/demo/
├── model/                  # Entity classes (User, Ride)
├── repository/             # MongoDB repositories
├── service/                # Business logic layer
├── controller/             # REST API endpoints
├── config/                 # Security & JWT configuration
├── dto/                    # Data Transfer Objects
├── exception/              # Custom exceptions and handlers
└── util/                   # Utility classes (JwtUtil)
```

## API Endpoints

### Authentication (Public)

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| POST | `/api/auth/register` | Register a new user | `{"username":"john","password":"1234","role":"ROLE_USER"}` |
| POST | `/api/auth/login` | Login and get JWT token | `{"username":"john","password":"1234"}` |

### User Endpoints (Requires ROLE_USER)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/rides` | Create a new ride request | Bearer Token |
| GET | `/api/v1/user/rides` | Get user's own rides | Bearer Token |

### Driver Endpoints (Requires ROLE_DRIVER)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/v1/driver/rides/requests` | View all pending ride requests | Bearer Token |
| POST | `/api/v1/driver/rides/{rideId}/accept` | Accept a ride | Bearer Token |

### Common Endpoints (Authenticated)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/rides/{rideId}/complete` | Complete a ride | Bearer Token |

## Testing with cURL

### 1. Register a USER
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

### 2. Register a DRIVER
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"driver1","password":"abcd","role":"ROLE_DRIVER"}'
```

### 3. Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234"}'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "role": "ROLE_USER"
}
```

### 4. Create a Ride (USER)
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer <YOUR_TOKEN>" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'
```

### 5. View Pending Rides (DRIVER)
```bash
curl -X GET http://localhost:8081/api/v1/driver/rides/requests \
-H "Authorization: Bearer <DRIVER_TOKEN>"
```

### 6. Accept a Ride (DRIVER)
```bash
curl -X POST http://localhost:8081/api/v1/driver/rides/{rideId}/accept \
-H "Authorization: Bearer <DRIVER_TOKEN>"
```

### 7. View My Rides (USER)
```bash
curl -X GET http://localhost:8081/api/v1/user/rides \
-H "Authorization: Bearer <USER_TOKEN>"
```

### 8. Complete a Ride (USER or DRIVER)
```bash
curl -X POST http://localhost:8081/api/v1/rides/{rideId}/complete \
-H "Authorization: Bearer <TOKEN>"
```

## Data Models

### User
```json
{
  "id": "string",
  "username": "string",
  "password": "string (bcrypt encoded)",
  "role": "ROLE_USER | ROLE_DRIVER"
}
```

### Ride
```json
{
  "id": "string",
  "userId": "string",
  "driverId": "string (nullable)",
  "pickupLocation": "string",
  "dropLocation": "string",
  "status": "REQUESTED | ACCEPTED | COMPLETED",
  "createdAt": "date"
}
```

## Validation Rules

- **Username**: Required, minimum 3 characters
- **Password**: Required, minimum 4 characters
- **Role**: Required, must be either `ROLE_USER` or `ROLE_DRIVER`
- **Pickup/Drop Location**: Required, cannot be blank

## Error Handling

All errors return in the following format:

```json
{
  "error": "ERROR_TYPE",
  "message": "Descriptive error message",
  "timestamp": "2025-01-20T12:00:00"
}
```

### Error Types:
- `VALIDATION_ERROR` - Input validation failed
- `NOT_FOUND` - Resource not found
- `BAD_REQUEST` - Invalid request
- `INTERNAL_SERVER_ERROR` - Server error

## Security Features

- **BCrypt Password Encoding** - All passwords are encrypted
- **JWT Authentication** - Stateless authentication
- **Role-based Authorization** - Different permissions for USER and DRIVER
- **CSRF Protection** - Disabled for stateless API
- **Session Management** - Stateless (no sessions)

## Business Rules

1. Only users with `ROLE_USER` can request rides
2. Only users with `ROLE_DRIVER` can accept rides
3. Rides must be in `REQUESTED` status to be accepted
4. Rides must be in `ACCEPTED` status to be completed
5. Only the passenger or assigned driver can complete a ride

## MongoDB Collections

- **users** - Stores user information with unique username index
- **rides** - Stores ride requests and their status

## Development Notes

- JWT tokens expire after 24 hours (86400000ms)
- The application uses port 8081
- MongoDB runs on default port 27017
- Database name: `rideshare`

## Troubleshooting

### MongoDB Connection Issues
```bash
# Check if MongoDB is running
sudo systemctl status mongodb

# Start MongoDB
sudo systemctl start mongodb
```

### Port 8081 Already in Use
Edit `src/main/resources/application.properties`:
```properties
server.port=8082
```

### JWT Token Issues
- Make sure to include `Bearer ` prefix in Authorization header
- Token format: `Authorization: Bearer <token>`
- Tokens expire after 24 hours

## License

This project is created for educational purposes.

## Author

Student Mini Project - RideShare Backend
