# Start Testing Advanced Features - Quick Guide

## 🎯 You Want to Test? Here's How!

---

## Step 1: Start MongoDB

```bash
sudo systemctl start mongod
```

Check it's running:
```bash
sudo systemctl status mongod
```

---

## Step 2: Start the Application

Open a terminal and run:

```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./gradlew bootRun
```

**Wait for:** `Started DemoApplication in X.XXX seconds`

**Keep this terminal open!**

---

## Step 3: Run Automated Tests

**Open a NEW terminal** and run:

```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./test-advanced.sh
```

This will automatically test all 14 advanced features!

---

## 📊 What Gets Tested

The automated script tests:

1. ✅ Search by keyword (OR query + Regex)
2. ✅ Filter by distance range
3. ✅ Filter by date range
4. ✅ Sort by fare
5. ✅ Filter by status + keyword
6. ✅ Advanced search with pagination
7. ✅ Get rides by specific date
8. ✅ Analytics: Rides per day
9. ✅ Analytics: Status summary

---

## 🎯 Expected Output

You should see something like:

```
=========================================
  RideShare - Advanced Features Test
=========================================

✓ Application is running

Step 2: Registering test user...
✓ PASSED: User registered successfully

Step 3: Creating test rides...
✓ PASSED: Created test rides

Step 4: Testing API 1 - Search by Keyword...
[
  {
    "id": "...",
    "pickupLocation": "Koramangala",
    ...
  }
]
✓ PASSED: Search by keyword works (found 2 rides)

[... more tests ...]

=========================================
           Test Summary
=========================================
Tests Passed: 12
Tests Failed: 0

✓ All advanced features are working correctly!
```

---

## 🔧 Manual Testing (Alternative)

If you prefer to test manually, use these commands:

### Quick Test 1: Search for "Koramangala"

```bash
# First, get a token
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"testuser","password":"1234","role":"ROLE_USER"}' \
| jq -r '.token')

# Create a ride
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer $TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'

# Search for "kor"
curl -X GET "http://localhost:8081/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer $TOKEN" | jq '.'
```

**Expected:** You'll see the ride you just created!

---

### Quick Test 2: Get Analytics

```bash
# Get rides per day
curl -X GET "http://localhost:8081/api/v1/analytics/rides-per-day" \
-H "Authorization: Bearer $TOKEN" | jq '.'
```

**Expected:**
```json
[
  {
    "date": "2025-12-06",
    "count": 1
  }
]
```

---

## 📚 Full Testing Documentation

For complete testing guide with all 14 APIs:
- **[TEST_ADVANCED_FEATURES.md](TEST_ADVANCED_FEATURES.md)** - Complete testing guide
- **[ADVANCED_API_DOCUMENTATION.md](ADVANCED_API_DOCUMENTATION.md)** - API reference

---

## ✅ Verification Checklist

After running tests, verify:

- [ ] MongoDB is running
- [ ] Application started successfully
- [ ] Test script ran without errors
- [ ] All tests passed
- [ ] Can search rides by keyword
- [ ] Can filter by date/distance
- [ ] Analytics endpoints work

---

## 🐛 Troubleshooting

### MongoDB not running
```bash
sudo systemctl start mongod
# OR
sudo systemctl start mongodb
```

### Application not running
```bash
./gradlew bootRun
# Wait for "Started DemoApplication"
```

### Tests fail with "Application is NOT running"
- Make sure Step 2 is complete
- Check application is on port 8081
- Wait for application to fully start

---

## 🎉 Success!

If you see **"All advanced features are working correctly!"** - you're done!

Your RideShare backend now has:
- ✅ 14 advanced APIs working
- ✅ MongoDB queries (OR, AND, Range, Regex)
- ✅ Aggregation pipelines
- ✅ Analytics features
- ✅ Pagination & sorting

**Ready to use!** 🚀
