# RideShare Backend - Testing Guide

## Quick Start Testing

### Step 1: Start the Application

```bash
# Option 1: Use the start script
./start.sh

# Option 2: Manual start
./gradlew bootRun
```

The application will start on `http://localhost:8081`

---

## Complete Testing Workflow

### Scenario: User Requests Ride → Driver Accepts → Ride Completed

### Step 1: Register a User (Passenger)

```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "john",
  "password": "1234",
  "role": "ROLE_USER"
}'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "role": "ROLE_USER"
}
```

**Save the token as `USER_TOKEN`**

---

### Step 2: Register a Driver

```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "driver1",
  "password": "abcd",
  "role": "ROLE_DRIVER"
}'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "driver1",
  "role": "ROLE_DRIVER"
}
```

**Save the token as `DRIVER_TOKEN`**

---

### Step 3: User Creates a Ride Request

```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}'
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "userId": "67a1b2c3d4e5f6a7b8c9d0e0",
  "driverId": null,
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "REQUESTED",
  "createdAt": "2025-01-20T12:00:00.000+00:00"
}
```

**Save the `id` as `RIDE_ID`**

---

### Step 4: User Views Their Rides

```bash
curl -X GET http://localhost:8081/api/v1/user/rides \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "id": "67a1b2c3d4e5f6a7b8c9d0e1",
    "userId": "67a1b2c3d4e5f6a7b8c9d0e0",
    "driverId": null,
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    "status": "REQUESTED",
    "createdAt": "2025-01-20T12:00:00.000+00:00"
  }
]
```

---

### Step 5: Driver Views Pending Ride Requests

```bash
curl -X GET http://localhost:8081/api/v1/driver/rides/requests \
-H "Authorization: Bearer DRIVER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "id": "67a1b2c3d4e5f6a7b8c9d0e1",
    "userId": "67a1b2c3d4e5f6a7b8c9d0e0",
    "driverId": null,
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    "status": "REQUESTED",
    "createdAt": "2025-01-20T12:00:00.000+00:00"
  }
]
```

---

### Step 6: Driver Accepts the Ride

```bash
curl -X POST http://localhost:8081/api/v1/driver/rides/RIDE_ID/accept \
-H "Authorization: Bearer DRIVER_TOKEN"
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "userId": "67a1b2c3d4e5f6a7b8c9d0e0",
  "driverId": "67a1b2c3d4e5f6a7b8c9d0e2",
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "ACCEPTED",
  "createdAt": "2025-01-20T12:00:00.000+00:00"
}
```

---

### Step 7: User or Driver Completes the Ride

```bash
# Using Driver Token
curl -X POST http://localhost:8081/api/v1/rides/RIDE_ID/complete \
-H "Authorization: Bearer DRIVER_TOKEN"

# OR using User Token
curl -X POST http://localhost:8081/api/v1/rides/RIDE_ID/complete \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "userId": "67a1b2c3d4e5f6a7b8c9d0e0",
  "driverId": "67a1b2c3d4e5f6a7b8c9d0e2",
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "COMPLETED",
  "createdAt": "2025-01-20T12:00:00.000+00:00"
}
```

---

## Testing Validation

### Test 1: Invalid Username (Too Short)

```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "jo",
  "password": "1234",
  "role": "ROLE_USER"
}'
```

**Expected Error:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Username must be at least 3 characters",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

### Test 2: Missing Pickup Location

```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "dropLocation": "Indiranagar"
}'
```

**Expected Error:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Pickup location is required",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

### Test 3: Invalid Role

```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "john",
  "password": "1234",
  "role": "ROLE_ADMIN"
}'
```

**Expected Error:**
```json
{
  "error": "BAD_REQUEST",
  "message": "Invalid role. Must be ROLE_USER or ROLE_DRIVER",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

## Testing Authorization

### Test 1: User Trying to Accept Ride (Should Fail)

```bash
curl -X POST http://localhost:8081/api/v1/driver/rides/RIDE_ID/accept \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** HTTP 403 Forbidden

---

### Test 2: Driver Trying to Create Ride (Should Fail)

```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer DRIVER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "A",
  "dropLocation": "B"
}'
```

**Expected Error:**
```json
{
  "error": "BAD_REQUEST",
  "message": "Only users with ROLE_USER can request rides",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

### Test 3: No Authorization Token

```bash
curl -X GET http://localhost:8081/api/v1/user/rides
```

**Expected:** HTTP 403 Forbidden

---

## Testing Business Logic

### Test 1: Accept Already Accepted Ride

1. Create a ride
2. Driver accepts it
3. Another driver tries to accept the same ride

**Expected Error:**
```json
{
  "error": "BAD_REQUEST",
  "message": "Ride is not in REQUESTED status",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

### Test 2: Complete Ride Without Accepting

1. Create a ride (status: REQUESTED)
2. Try to complete it without accepting

**Expected Error:**
```json
{
  "error": "BAD_REQUEST",
  "message": "Ride must be ACCEPTED before it can be completed",
  "timestamp": "2025-01-20T12:00:00"
}
```

---

## Using Postman

1. Import the `RideShare-Postman-Collection.json` file
2. Set the variables:
   - `user_token`: JWT token from user login
   - `driver_token`: JWT token from driver login
   - `ride_id`: Ride ID from create ride response
3. Run the requests in order

---

## Troubleshooting

### Error: Connection refused
- Check if the application is running on port 8081
- Run: `./gradlew bootRun`

### Error: Authentication failed
- Make sure to use the correct token
- Token format: `Authorization: Bearer <token>`
- Tokens expire after 24 hours

### Error: MongoDB connection
- Ensure MongoDB is running: `sudo systemctl status mongod`
- Start MongoDB: `sudo systemctl start mongod`

---

## Success Checklist

- [ ] User can register and login
- [ ] Driver can register and login
- [ ] User can create a ride request
- [ ] User can view their own rides
- [ ] Driver can view all pending ride requests
- [ ] Driver can accept a ride
- [ ] User or Driver can complete a ride
- [ ] Validation errors return proper error messages
- [ ] Unauthorized requests are rejected
- [ ] Business logic rules are enforced
