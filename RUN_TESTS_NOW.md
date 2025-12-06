# 🚀 Run Tests Now - Step by Step

## You Are Here: Ready to Test Your Application

Follow these exact steps in your terminal:

---

## Terminal 1: Start MongoDB & Application

### Step 1: Start MongoDB
```bash
sudo systemctl start mongod
```
**Enter your password when prompted**

### Step 2: Verify MongoDB is Running
```bash
sudo systemctl status mongod
```
**Look for:** "active (running)" in green
**Press 'q' to exit the status view**

### Step 3: Navigate to Project Directory
```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
```

### Step 4: Start the Application
```bash
./gradlew bootRun
```

**Wait for this message:**
```
Started DemoApplication in X.XXX seconds (process running for X.XXX)
```

**✅ When you see this → Your application is running!**

**KEEP THIS TERMINAL OPEN** - Don't close it or press Ctrl+C

---

## Terminal 2: Run Tests (Open a NEW Terminal)

### Step 5: Open a New Terminal Window
**Press:** Ctrl+Shift+T (or open a new terminal window)

### Step 6: Navigate to Project Directory
```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
```

### Step 7: Run the Automated Test Script
```bash
./test-api.sh
```

---

## What You Should See

### ✅ SUCCESS Output:
```
=========================================
  RideShare Backend - API Test Suite
=========================================

✓ Application is running

Step 2: Testing User Registration...
-------------------------------------------
{
  "token": "eyJhbGci...",
  "username": "testuser",
  "role": "ROLE_USER"
}
✓ PASSED: User registration successful

Step 3: Testing Driver Registration...
-------------------------------------------
✓ PASSED: Driver registration successful

Step 4: Testing User Login...
✓ PASSED: User login successful

Step 5: Testing Create Ride (User)...
✓ PASSED: Ride creation successful

Step 6: Testing View User's Rides...
✓ PASSED: View user rides successful

Step 7: Testing View Pending Rides (Driver)...
✓ PASSED: View pending rides successful

Step 8: Testing Accept Ride (Driver)...
✓ PASSED: Accept ride successful

Step 9: Testing Complete Ride (Driver)...
✓ PASSED: Complete ride successful

Step 10: Testing Validation Errors...
✓ PASSED: Validation error handling works

Step 11: Testing Authorization (Negative Test)...
✓ PASSED: Authorization control works

=========================================
           Test Summary
=========================================
Tests Passed: 11
Tests Failed: 0

✓ All tests passed! Your application is working correctly!
```

**If you see this → YOUR APPLICATION IS 100% CORRECT! 🎉**

---

## Quick Manual Test (Alternative)

If you don't want to run the full test script, try this quick test:

### Test 1: Register a User
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "role": "ROLE_USER"
}
```

### Test 2: Copy the Token and Create a Ride

Replace `YOUR_TOKEN_HERE` with the actual token from above:

```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer YOUR_TOKEN_HERE" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'
```

**Expected Response:**
```json
{
  "id": "67a1b2c3d4e5f6a7b8c9d0e1",
  "userId": "...",
  "driverId": null,
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "REQUESTED",
  "createdAt": "2025-01-20T12:00:00.000+00:00"
}
```

**✅ If both tests work → Your application is correct!**

---

## Troubleshooting

### Problem: "Application is NOT running"
**Solution:**
- Go back to Terminal 1
- Make sure you ran `./gradlew bootRun`
- Wait for "Started DemoApplication" message

### Problem: MongoDB connection failed
**Solution:**
```bash
# Check if MongoDB is running
sudo systemctl status mongod

# If not running, start it
sudo systemctl start mongod
```

### Problem: Port 8081 already in use
**Solution:**
```bash
# Find what's using port 8081
sudo lsof -i :8081

# Kill it (replace <PID> with the actual process ID)
sudo kill -9 <PID>

# Then restart your application
./gradlew bootRun
```

### Problem: "command not found: jq"
**Solution:**
```bash
# Install jq for better JSON formatting (optional)
sudo apt install jq

# Or run the test script without jq (it will still work)
```

---

## Stop the Application

When you're done testing:

1. Go to Terminal 1 (where the app is running)
2. Press `Ctrl+C` to stop the application
3. Optional: Stop MongoDB
   ```bash
   sudo systemctl stop mongod
   ```

---

## Summary

**What you need to do:**

1. ✅ Open Terminal 1 → Start MongoDB → Start Application
2. ✅ Open Terminal 2 → Run `./test-api.sh`
3. ✅ Check results → All tests should pass

**That's it!** Simple and straightforward.

---

## Next Steps After Testing

Once all tests pass:

1. ✅ Your project is complete and working correctly
2. 📝 Review documentation in [README.md](README.md)
3. 🎯 Your application is ready for submission/deployment

**Good luck! 🚀**
