# Complete Testing Instructions - RideShare Backend

## How to Know If Your Application Is Working Correctly

Follow these steps to verify your RideShare backend is working perfectly.

---

## Step 1: Prerequisites ✓

### Check Java Installation
```bash
java -version
```
**Expected:** Java 21 or higher
**Status:** ✅ Already verified (Java 21 installed)

### Check MongoDB Installation
```bash
mongod --version
```
**Expected:** MongoDB version displayed
**Status:** ✅ Already verified (MongoDB 7.0.20 installed)

### Check Build Status
```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./gradlew clean build -x test
```
**Expected:** `BUILD SUCCESSFUL`
**Status:** ✅ Already verified (Build successful)

---

## Step 2: Start MongoDB

Open a **NEW terminal** and run:

```bash
sudo systemctl start mongod
```

**Verify it's running:**
```bash
sudo systemctl status mongod
```

**Expected output:** Should show "active (running)"

**Alternative if systemctl doesn't work:**
```bash
sudo mongod --dbpath /var/lib/mongodb --logpath /var/log/mongodb/mongod.log --fork
```

---

## Step 3: Start the Application

In your **main terminal**, navigate to the project directory and run:

```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./gradlew bootRun
```

**Wait for this message:**
```
Started DemoApplication in X.XXX seconds (process running for X.XXX)
```

**✅ If you see this message:** Application is running correctly!
**❌ If you see errors:** Check the error message and troubleshoot below

---

## Step 4: Test the Application

### Option A: Automated Testing (Recommended)

Open a **NEW terminal** (keep the application running in the first terminal):

```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./test-api.sh
```

**What this does:**
- Automatically tests all 11 endpoints
- Shows you PASS/FAIL for each test
- Gives you a final score

**Expected output:**
```
✓ PASSED: User registration successful
✓ PASSED: Driver registration successful
✓ PASSED: User login successful
✓ PASSED: Ride creation successful
✓ PASSED: View user rides successful
✓ PASSED: View pending rides successful
✓ PASSED: Accept ride successful
✓ PASSED: Complete ride successful
✓ PASSED: Validation error handling works
✓ PASSED: Authorization control works

Tests Passed: 11
Tests Failed: 0
✓ All tests passed! Your application is working correctly!
```

**✅ If all tests pass:** Your application is 100% correct!
**❌ If some tests fail:** See troubleshooting section below

---

### Option B: Manual Testing

If you prefer to test manually, run these commands one by one:

#### Test 1: Register a User
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

**Look for:** A response with `"token"`, `"username"`, and `"role"`
**Copy the token** - you'll need it!

#### Test 2: Create a Ride
Replace `YOUR_TOKEN` with the token from Test 1:
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer YOUR_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"A","dropLocation":"B"}'
```

**Look for:** A response with `"id"`, `"status": "REQUESTED"`

**✅ If both work:** Your application is working!

---

## Step 5: Verify All Features

Use the complete test guide for detailed testing:

```bash
# Read the complete testing guide
cat HOW_TO_TEST.md
```

Or open [HOW_TO_TEST.md](HOW_TO_TEST.md) in your editor.

---

## Quick Test Summary

| Test | What It Checks | How to Verify |
|------|----------------|---------------|
| **Registration** | Can users register? | Run test-api.sh or manual register command |
| **Login** | Can users login? | Check if JWT token is returned |
| **Create Ride** | Can users create rides? | Check if ride ID is returned with REQUESTED status |
| **View Rides** | Can users see their rides? | Check if rides list is returned |
| **Driver Accept** | Can drivers accept rides? | Check if status changes to ACCEPTED |
| **Complete Ride** | Can rides be completed? | Check if status changes to COMPLETED |
| **Validation** | Are invalid inputs rejected? | Try short username, should get error |
| **Authorization** | Are permissions enforced? | Try driver endpoint with user token, should fail |

---

## Common Issues & Solutions

### Issue 1: "Connection refused" or "Cannot connect"

**Cause:** Application is not running

**Solution:**
```bash
# Check if app is running
ps aux | grep "DemoApplication"

# If not running, start it
./gradlew bootRun
```

---

### Issue 2: "MongoDB connection failed"

**Cause:** MongoDB is not running

**Solution:**
```bash
# Check MongoDB status
sudo systemctl status mongod

# Start MongoDB
sudo systemctl start mongod

# Verify
sudo systemctl is-active mongod
```

---

### Issue 3: Port 8081 already in use

**Cause:** Another application is using port 8081

**Solution:**
```bash
# Check what's using port 8081
sudo lsof -i :8081

# Kill the process
sudo kill -9 <PID>

# OR change port in application.properties
# Edit: src/main/resources/application.properties
# Change: server.port=8082
```

---

### Issue 4: "Invalid token" or "Access Denied"

**Cause:** Token expired or incorrect

**Solution:**
- Tokens expire after 24 hours
- Login again to get a fresh token
- Make sure to include `Bearer ` before the token
- Format: `Authorization: Bearer <token>`

---

### Issue 5: Build fails

**Solution:**
```bash
# Clean and rebuild
./gradlew clean
./gradlew build -x test

# Check for error messages in output
```

---

## Testing Checklist

Use this checklist to verify everything:

### Basic Functionality
- [ ] Application starts without errors
- [ ] MongoDB is running
- [ ] Can register a user
- [ ] Can register a driver
- [ ] Can login
- [ ] Receives JWT token

### User Features (ROLE_USER)
- [ ] Can create a ride
- [ ] Can view own rides
- [ ] Ride has status "REQUESTED"
- [ ] Can complete a ride

### Driver Features (ROLE_DRIVER)
- [ ] Can view pending rides
- [ ] Can accept a ride
- [ ] Ride status changes to "ACCEPTED"
- [ ] Can complete a ride

### Validation & Security
- [ ] Short username is rejected
- [ ] Missing fields are rejected
- [ ] Invalid role is rejected
- [ ] User cannot access driver endpoints
- [ ] Driver cannot create rides
- [ ] Proper error messages displayed

### Advanced Tests
- [ ] Cannot accept already accepted ride
- [ ] Cannot complete non-accepted ride
- [ ] Only passenger/driver can complete ride
- [ ] Tokens expire after 24 hours

---

## Expected Results Summary

### ✅ CORRECT Application Behavior

1. **Registration:**
   - Returns: `{"token": "...", "username": "...", "role": "ROLE_USER"}`
   - Password is encrypted in database (BCrypt)

2. **Create Ride:**
   - Returns: Ride object with `id`, `status: "REQUESTED"`, `driverId: null`

3. **Accept Ride:**
   - Status changes: `REQUESTED` → `ACCEPTED`
   - `driverId` is set

4. **Complete Ride:**
   - Status changes: `ACCEPTED` → `COMPLETED`

5. **Validation:**
   - Invalid input returns: `{"error": "VALIDATION_ERROR", "message": "..."}`

6. **Authorization:**
   - Unauthorized access returns: HTTP 403 Forbidden

---

## Verification Steps

### Final Verification (5 minutes)

1. **Start MongoDB:**
   ```bash
   sudo systemctl start mongod
   ```

2. **Start Application:**
   ```bash
   ./gradlew bootRun
   ```
   Wait for "Started DemoApplication" message

3. **Run Automated Tests:**
   ```bash
   # In a new terminal
   ./test-api.sh
   ```

4. **Check Results:**
   - If all tests pass → ✅ **Application is correct!**
   - If some tests fail → Check error messages and troubleshoot

---

## What Success Looks Like

### Automated Test Success Output:
```
=========================================
  RideShare Backend - API Test Suite
=========================================

✓ Application is running

Step 2: Testing User Registration...
✓ PASSED: User registration successful

Step 3: Testing Driver Registration...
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

---

## Next Steps After Testing

Once all tests pass:

1. ✅ **Your application is ready for submission**
2. 📝 **Review the documentation:**
   - [README.md](README.md) - Complete documentation
   - [ARCHITECTURE.md](ARCHITECTURE.md) - System design
   - [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Feature checklist

3. 🚀 **Optional enhancements:**
   - Deploy to cloud (Heroku, AWS)
   - Add Swagger documentation
   - Implement additional features

---

## Quick Reference

| File | Purpose |
|------|---------|
| `test-api.sh` | Automated testing script |
| `HOW_TO_TEST.md` | Detailed testing guide |
| `TESTING_GUIDE.md` | Comprehensive test scenarios |
| `QUICK_START.md` | Quick setup guide |
| `README.md` | Complete documentation |

---

## Need Help?

If you encounter issues:

1. Check the error message carefully
2. Review the troubleshooting section above
3. Ensure MongoDB is running: `sudo systemctl status mongod`
4. Ensure application is running: `ps aux | grep DemoApplication`
5. Check application logs in the terminal where you ran `./gradlew bootRun`

---

## Summary

**To test if your application is correct:**

1. Start MongoDB: `sudo systemctl start mongod`
2. Start Application: `./gradlew bootRun`
3. Run Tests: `./test-api.sh`
4. Check Results: Look for "All tests passed!"

**That's it!** If all tests pass, your application is 100% correct and ready for use! 🎉
