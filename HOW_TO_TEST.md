# How to Test the RideShare Backend

This guide shows you **exactly how to test** if your application is working correctly.

---

## Testing Methods (Choose One)

### Method 1: Automated Testing (Easiest) ✅

Run the automated test script that will test all endpoints:

```bash
./test-api.sh
```

**What it tests:**
- ✓ Application is running
- ✓ User registration
- ✓ Driver registration
- ✓ Login functionality
- ✓ Create ride
- ✓ View rides
- ✓ Accept ride
- ✓ Complete ride
- ✓ Validation errors
- ✓ Authorization controls

**Expected Output:**
```
✓ PASSED: User registration successful
✓ PASSED: Driver registration successful
✓ PASSED: User login successful
...
Tests Passed: 11
Tests Failed: 0
✓ All tests passed! Your application is working correctly!
```

---

### Method 2: Manual Testing with cURL

Follow these steps to manually test each feature:

#### Prerequisites
1. **Start MongoDB:**
   ```bash
   sudo systemctl start mongod
   ```

2. **Start the Application:**
   ```bash
   ./gradlew bootRun
   ```

   Wait for: `Started DemoApplication in X.XXX seconds`

---

## Manual Testing Steps

### Test 1: Register a User ✅

**Command:**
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

**✓ SUCCESS if:** You receive a token, username, and role
**✗ FAILED if:** Error message appears

**SAVE THE TOKEN** - You'll need it for the next steps!

---

### Test 2: Register a Driver ✅

**Command:**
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

**✓ SUCCESS if:** You receive a token with ROLE_DRIVER
**SAVE THIS TOKEN TOO** - for driver operations

---

### Test 3: Login ✅

**Command:**
```bash
curl -X POST http://localhost:8081/api/auth/login \
-H "Content-Type: application/json" \
-d '{
  "username": "john",
  "password": "1234"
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

**✓ SUCCESS if:** Login returns a valid token
**✗ FAILED if:** "Invalid credentials" or error message

---

### Test 4: Create a Ride (User) ✅

**Replace `YOUR_USER_TOKEN` with the token from Test 1**

**Command:**
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer YOUR_USER_TOKEN" \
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

**✓ SUCCESS if:**
- You get an `id`
- `status` is "REQUESTED"
- `driverId` is null

**SAVE THE RIDE ID** - You'll need it later!

---

### Test 5: View User's Rides ✅

**Command:**
```bash
curl -X GET http://localhost:8081/api/v1/user/rides \
-H "Authorization: Bearer YOUR_USER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "id": "67a1b2c3d4e5f6a7b8c9d0e1",
    "userId": "...",
    "status": "REQUESTED",
    ...
  }
]
```

**✓ SUCCESS if:** You see the ride you created in the list

---

### Test 6: View Pending Rides (Driver) ✅

**Replace `YOUR_DRIVER_TOKEN` with the token from Test 2**

**Command:**
```bash
curl -X GET http://localhost:8081/api/v1/driver/rides/requests \
-H "Authorization: Bearer YOUR_DRIVER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "id": "67a1b2c3d4e5f6a7b8c9d0e1",
    "status": "REQUESTED",
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    ...
  }
]
```

**✓ SUCCESS if:** You see all rides with status "REQUESTED"

---

### Test 7: Accept Ride (Driver) ✅

**Replace `RIDE_ID` with the ID from Test 4**

**Command:**
```bash
curl -X POST http://localhost:8081/api/v1/driver/rides/RIDE_ID/accept \
-H "Authorization: Bearer YOUR_DRIVER_TOKEN"
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "userId": "...",
  "driverId": "67a1b2c3d4e5f6a7b8c9d0e2",
  "status": "ACCEPTED",
  ...
}
```

**✓ SUCCESS if:**
- `status` changed to "ACCEPTED"
- `driverId` is now set (not null)

---

### Test 8: Complete Ride ✅

**Command:**
```bash
curl -X POST http://localhost:8081/api/v1/rides/RIDE_ID/complete \
-H "Authorization: Bearer YOUR_DRIVER_TOKEN"
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "status": "COMPLETED",
  ...
}
```

**✓ SUCCESS if:** `status` is "COMPLETED"

---

## Testing Validation (Error Handling)

### Test 9: Invalid Username (Too Short) ✅

**Command:**
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "ab",
  "password": "1234",
  "role": "ROLE_USER"
}'
```

**Expected Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Username must be at least 3 characters",
  "timestamp": "2025-01-20T12:00:00"
}
```

**✓ SUCCESS if:** You get a validation error

---

### Test 10: Missing Required Field ✅

**Command:**
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer YOUR_USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "dropLocation": "Indiranagar"
}'
```

**Expected Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Pickup location is required",
  "timestamp": "2025-01-20T12:00:00"
}
```

**✓ SUCCESS if:** Validation catches the missing field

---

### Test 11: Authorization Test (Should Fail) ✅

Try to access driver endpoint with user token:

**Command:**
```bash
curl -X GET http://localhost:8081/api/v1/driver/rides/requests \
-H "Authorization: Bearer YOUR_USER_TOKEN"
```

**Expected:** HTTP 403 Forbidden

**✓ SUCCESS if:** Request is denied (403 status code)

---

## Method 3: Using Postman

1. **Import the collection:**
   - Open Postman
   - Click Import
   - Select `RideShare-Postman-Collection.json`

2. **Set up variables:**
   - Click on the collection
   - Go to Variables tab
   - Set `user_token`, `driver_token`, `ride_id` after getting them from responses

3. **Run requests in order:**
   - Authentication → Register User
   - Authentication → Register Driver
   - Authentication → Login User
   - User Endpoints → Create Ride
   - Driver Endpoints → View Pending Rides
   - Driver Endpoints → Accept Ride
   - Common Endpoints → Complete Ride

---

## Troubleshooting

### Problem: "Connection refused"

**Solution:**
```bash
# Check if application is running
ps aux | grep java

# If not running, start it:
./gradlew bootRun
```

---

### Problem: "Authentication failed"

**Possible causes:**
1. Token expired (tokens last 24 hours)
2. Wrong token used
3. Token format incorrect

**Solution:**
- Login again to get a fresh token
- Make sure to include `Bearer ` before the token
- Format: `Authorization: Bearer <token>`

---

### Problem: MongoDB connection error

**Solution:**
```bash
# Check MongoDB status
sudo systemctl status mongod

# If not running, start it
sudo systemctl start mongod

# Verify it's listening
sudo netstat -tulpn | grep 27017
```

---

### Problem: "Ride not found" or "User not found"

**Solution:**
- Make sure you're using the correct IDs from previous responses
- IDs are case-sensitive
- Don't use example IDs from documentation

---

## Success Checklist

After completing all tests, verify:

- [ ] User registration works
- [ ] Driver registration works
- [ ] Login returns JWT token
- [ ] User can create rides
- [ ] User can view their rides
- [ ] Driver can see pending rides
- [ ] Driver can accept rides
- [ ] Rides can be completed
- [ ] Validation errors work correctly
- [ ] Authorization prevents unauthorized access

**If all boxes are checked:** ✅ **Your application is working perfectly!**

---

## Quick Verification Commands

Run these commands in order to quickly verify everything works:

```bash
# Save these as environment variables for easier testing
export BASE_URL="http://localhost:8081"

# 1. Register and save user token
export USER_TOKEN=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"testuser","password":"1234","role":"ROLE_USER"}' | jq -r '.token')

# 2. Register and save driver token
export DRIVER_TOKEN=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"testdriver","password":"abcd","role":"ROLE_DRIVER"}' | jq -r '.token')

# 3. Create ride and save ID
export RIDE_ID=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"A","dropLocation":"B"}' | jq -r '.id')

# 4. Accept the ride
curl -X POST $BASE_URL/api/v1/driver/rides/$RIDE_ID/accept \
-H "Authorization: Bearer $DRIVER_TOKEN"

# 5. Complete the ride
curl -X POST $BASE_URL/api/v1/rides/$RIDE_ID/complete \
-H "Authorization: Bearer $DRIVER_TOKEN"
```

**Note:** Requires `jq` to be installed. Install with: `sudo apt install jq`

---

## Final Check

Run the automated test script to verify everything:

```bash
./test-api.sh
```

If you see: **"✓ All tests passed! Your application is working correctly!"**

🎉 **Congratulations! Your RideShare backend is working perfectly!**
