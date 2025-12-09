# Testing Advanced Features - Step by Step Guide

## 🚀 Quick Start

### Step 1: Start MongoDB (if not running)
```bash
sudo systemctl start mongod
```

### Step 2: Start the Application
```bash
cd "/home/prince-kumar/Downloads/demo (2)/demo"
./gradlew bootRun
```

Wait for: `Started DemoApplication`

---

## 📋 Testing Guide

### Prerequisites: Get Authentication Tokens

First, register users and get tokens:

```bash
# Register a user
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"testuser","password":"1234","role":"ROLE_USER"}'

# Save the token from response as USER_TOKEN

# Register a driver
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"testdriver","password":"abcd","role":"ROLE_DRIVER"}'

# Save the token from response as DRIVER_TOKEN
```

---

## 🧪 Test Each Advanced API

### Setup: Create Some Test Rides

First, create rides with different properties to test filtering:

```bash
# Create Ride 1 - Koramangala to Indiranagar
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}'

# Create Ride 2 - MG Road to Airport
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "MG Road",
  "dropLocation": "Airport"
}'

# Create Ride 3 - Whitefield to Koramangala
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "Whitefield",
  "dropLocation": "Koramangala"
}'
```

---

### Test 1: Search by Keyword (OR Query + Regex)

**Purpose:** Find rides where pickup OR drop contains "kor"

```bash
curl -X GET "http://localhost:8081/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Should return rides with "Koramangala" in pickup or drop

---

### Test 2: Filter by Distance Range

**Purpose:** Get rides between 2-10 km

```bash
curl -X GET "http://localhost:8081/api/v1/rides/filter-distance?min=2&max=10" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns rides within distance range (if distanceKm is set)

---

### Test 3: Filter by Date Range

**Purpose:** Get rides from today to next week

```bash
# Get today's date in YYYY-MM-DD format
TODAY=$(date +%Y-%m-%d)
NEXT_WEEK=$(date -d "+7 days" +%Y-%m-%d)

curl -X GET "http://localhost:8081/api/v1/rides/filter-date-range?start=$TODAY&end=$NEXT_WEEK" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns all rides created today

---

### Test 4: Sort Rides by Fare

**Purpose:** Sort rides by fare (descending)

```bash
curl -X GET "http://localhost:8081/api/v1/rides/sort?order=desc" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns rides sorted by fareAmount (highest first)

---

### Test 5: Get Rides for Specific User

**Purpose:** Get all rides for a user

```bash
# Replace USER_ID with actual user ID from create ride response
curl -X GET "http://localhost:8081/api/v1/rides/user/USER_ID" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns all rides for that user

---

### Test 6: Get User Rides by Status

**Purpose:** Get REQUESTED rides for a user

```bash
curl -X GET "http://localhost:8081/api/v1/rides/user/USER_ID/status/REQUESTED" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns only REQUESTED rides for that user

---

### Test 7: Get Driver's Active Rides

**Purpose:** Get driver's REQUESTED or ACCEPTED rides

```bash
curl -X GET "http://localhost:8081/api/v1/driver/DRIVER_ID/active-rides" \
-H "Authorization: Bearer DRIVER_TOKEN"
```

**Expected:** Returns active rides (after driver accepts some)

---

### Test 8: Filter by Status AND Keyword

**Purpose:** Find REQUESTED rides containing "kor"

```bash
curl -X GET "http://localhost:8081/api/v1/rides/filter-status?status=REQUESTED&search=kor" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns REQUESTED rides with "kor" in location

---

### Test 9: Advanced Search with Pagination

**Purpose:** Search with multiple filters, sorted, paginated

```bash
curl -X GET "http://localhost:8081/api/v1/rides/advanced-search?search=kor&status=REQUESTED&sort=fareAmount&order=desc&page=0&size=10" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns filtered, sorted, and paginated results

---

### Test 10: Rides Per Day (Analytics)

**Purpose:** Get count of rides grouped by date

```bash
curl -X GET "http://localhost:8081/api/v1/analytics/rides-per-day" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "date": "2025-12-06",
    "count": 3
  }
]
```

---

### Test 11: Driver Summary (Analytics)

**Purpose:** Get driver statistics

```bash
# First, have driver accept some rides, then:
curl -X GET "http://localhost:8081/api/v1/analytics/driver/DRIVER_ID/summary" \
-H "Authorization: Bearer DRIVER_TOKEN"
```

**Expected Response:**
```json
{
  "totalRides": 5,
  "completedRides": 3,
  "cancelledRides": 0,
  "avgDistance": 7.5,
  "totalFare": 850.0
}
```

---

### Test 12: User Spending (Analytics)

**Purpose:** Get user's total spending

```bash
curl -X GET "http://localhost:8081/api/v1/analytics/user/USER_ID/spending" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected Response:**
```json
{
  "totalSpent": 1200.0,
  "totalCompletedRides": 10
}
```

---

### Test 13: Status Summary (Analytics)

**Purpose:** Get rides count by status

```bash
curl -X GET "http://localhost:8081/api/v1/analytics/status-summary" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected Response:**
```json
[
  {
    "status": "REQUESTED",
    "count": 3
  },
  {
    "status": "ACCEPTED",
    "count": 1
  }
]
```

---

### Test 14: Get Rides by Specific Date

**Purpose:** Get all rides on today's date

```bash
TODAY=$(date +%Y-%m-%d)

curl -X GET "http://localhost:8081/api/v1/rides/date/$TODAY" \
-H "Authorization: Bearer USER_TOKEN"
```

**Expected:** Returns all rides created today

---

## 🔥 Automated Test Script

I'll create an automated test script for you:

```bash
#!/bin/bash

echo "🚀 Testing Advanced Features..."
echo ""

# Base URL
BASE_URL="http://localhost:8081"

# Register and get tokens
echo "1. Registering user..."
USER_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"advuser","password":"1234","role":"ROLE_USER"}')

USER_TOKEN=$(echo $USER_RESPONSE | jq -r '.token')
echo "✓ User token: ${USER_TOKEN:0:20}..."

echo ""
echo "2. Creating test rides..."
RIDE1=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}')

RIDE2=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"MG Road","dropLocation":"Airport"}')

echo "✓ Created 2 test rides"

echo ""
echo "3. Testing search by keyword..."
SEARCH_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer $USER_TOKEN")

COUNT=$(echo $SEARCH_RESULT | jq '. | length')
echo "✓ Found $COUNT rides with 'kor'"

echo ""
echo "4. Testing date filter..."
TODAY=$(date +%Y-%m-%d)
DATE_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/date/$TODAY" \
-H "Authorization: Bearer $USER_TOKEN")

COUNT=$(echo $DATE_RESULT | jq '. | length')
echo "✓ Found $COUNT rides today"

echo ""
echo "5. Testing analytics: rides per day..."
ANALYTICS=$(curl -s -X GET "$BASE_URL/api/v1/analytics/rides-per-day" \
-H "Authorization: Bearer $USER_TOKEN")

echo "✓ Analytics result:"
echo $ANALYTICS | jq '.'

echo ""
echo "6. Testing status summary..."
STATUS=$(curl -s -X GET "$BASE_URL/api/v1/analytics/status-summary" \
-H "Authorization: Bearer $USER_TOKEN")

echo "✓ Status summary:"
echo $STATUS | jq '.'

echo ""
echo "🎉 All tests completed!"
```

Save this as `test-advanced.sh` and run:
```bash
chmod +x test-advanced.sh
./test-advanced.sh
```

---

## 📊 Test Scenarios

### Scenario 1: Complete Search Flow

1. Create 5 rides with different locations
2. Search for "koramangala"
3. Filter by distance 5-15 km
4. Sort by fare descending
5. Paginate results (page 0, size 2)

### Scenario 2: Analytics Flow

1. Create multiple rides
2. Accept some with driver
3. Complete some rides
4. Check driver summary
5. Check user spending
6. Check status distribution

### Scenario 3: Date-based Queries

1. Create rides on different dates
2. Filter by date range (last week)
3. Get rides for today
4. View rides per day analytics

---

## ✅ Verification Checklist

Test each feature:

- [ ] Search by keyword works (OR query)
- [ ] Distance filter works (range query)
- [ ] Date range filter works
- [ ] Sorting works (ASC/DESC)
- [ ] User rides filter works
- [ ] User + status filter works (AND)
- [ ] Driver active rides works
- [ ] Status + keyword filter works (AND + OR)
- [ ] Advanced search with pagination works
- [ ] Rides per day analytics works
- [ ] Driver summary analytics works
- [ ] User spending analytics works
- [ ] Status summary analytics works
- [ ] Specific date query works

---

## 🐛 Troubleshooting

### Issue: Empty results

**Problem:** Queries return empty arrays

**Solution:**
- Make sure rides are created first
- Check that fields like `distanceKm` and `fareAmount` have values
- Use database to manually set values if needed

### Issue: Date filters not working

**Problem:** Date range returns no results

**Solution:**
- Use correct date format: `YYYY-MM-DD`
- Check that `createdDate` field is set on rides

### Issue: Analytics returns null

**Problem:** Aggregations return null

**Solution:**
- Ensure rides exist in database
- Check that required fields are not null
- Match filters may be too restrictive

---

## 💡 Tips

1. **Use jq for pretty printing:**
   ```bash
   curl ... | jq '.'
   ```

2. **Save tokens as variables:**
   ```bash
   export USER_TOKEN="your_token_here"
   curl -H "Authorization: Bearer $USER_TOKEN" ...
   ```

3. **Test incrementally:**
   - Start with simple queries
   - Move to complex ones
   - Verify each step

4. **Check MongoDB directly:**
   ```bash
   mongosh rideshare
   db.rides.find().pretty()
   ```

---

## 🎯 Success Indicators

Your features work correctly if:

1. ✅ Search returns rides with matching text
2. ✅ Filters narrow down results correctly
3. ✅ Sorting changes order as expected
4. ✅ Pagination limits results per page
5. ✅ Analytics show correct counts and sums
6. ✅ All endpoints return valid JSON
7. ✅ No 500 errors occur

---

**Ready to test!** Start with the simple queries and work your way up to complex ones! 🚀
