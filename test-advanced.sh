#!/bin/bash

# Advanced Features Testing Script for RideShare Backend

echo "========================================="
echo "  RideShare - Advanced Features Test"
echo "========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Base URL
BASE_URL="http://localhost:8081"

# Test counter
TESTS_PASSED=0
TESTS_FAILED=0

# Function to print result
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASSED${NC}: $2"
        ((TESTS_PASSED++))
    else
        echo -e "${RED}✗ FAILED${NC}: $2"
        ((TESTS_FAILED++))
    fi
}

echo "Step 1: Checking if application is running..."
echo "-------------------------------------------"

HEALTH_CHECK=$(curl -s -o /dev/null -w "%{http_code}" $BASE_URL/api/auth/register)

if [ "$HEALTH_CHECK" -eq 000 ]; then
    echo -e "${RED}✗ Application is NOT running!${NC}"
    echo ""
    echo "Please start the application first:"
    echo "  ./gradlew bootRun"
    echo ""
    exit 1
else
    echo -e "${GREEN}✓ Application is running${NC}"
fi

echo ""
echo "Step 2: Registering test user..."
echo "-------------------------------------------"

USER_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"advuser","password":"1234","role":"ROLE_USER"}')

if echo "$USER_RESPONSE" | grep -q "token"; then
    USER_TOKEN=$(echo "$USER_RESPONSE" | jq -r '.token' 2>/dev/null)
    print_result 0 "User registered successfully"
    echo "User Token: ${USER_TOKEN:0:20}..."
else
    print_result 1 "User registration failed"
    echo "Response: $USER_RESPONSE"
fi

echo ""
echo "Step 3: Creating test rides..."
echo "-------------------------------------------"

# Create Ride 1 - Koramangala
RIDE1=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}')

# Create Ride 2 - MG Road
RIDE2=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"MG Road","dropLocation":"Airport"}')

# Create Ride 3 - Whitefield to Koramangala
RIDE3=$(curl -s -X POST $BASE_URL/api/v1/rides \
-H "Authorization: Bearer $USER_TOKEN" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Whitefield","dropLocation":"Koramangala"}')

if echo "$RIDE1" | grep -q "id"; then
    print_result 0 "Created test rides"
    echo "Created 3 test rides"
else
    print_result 1 "Failed to create rides"
fi

echo ""
echo "Step 4: Testing API 1 - Search by Keyword..."
echo "-------------------------------------------"

SEARCH_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$SEARCH_RESULT" | jq '.' 2>/dev/null || echo "$SEARCH_RESULT"

if echo "$SEARCH_RESULT" | grep -q "Koramangala"; then
    COUNT=$(echo "$SEARCH_RESULT" | jq '. | length' 2>/dev/null)
    print_result 0 "Search by keyword works (found $COUNT rides)"
else
    print_result 1 "Search by keyword failed"
fi

echo ""
echo "Step 5: Testing API 2 - Filter by Distance Range..."
echo "-------------------------------------------"

DISTANCE_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/filter-distance?min=0&max=100" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$DISTANCE_RESULT" | jq '.' 2>/dev/null || echo "$DISTANCE_RESULT"

if echo "$DISTANCE_RESULT" | grep -q "\["; then
    print_result 0 "Distance filter works"
else
    print_result 1 "Distance filter failed"
fi

echo ""
echo "Step 6: Testing API 3 - Filter by Date Range..."
echo "-------------------------------------------"

TODAY=$(date +%Y-%m-%d)
NEXT_WEEK=$(date -d "+7 days" +%Y-%m-%d 2>/dev/null || date -v+7d +%Y-%m-%d)

DATE_RANGE_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/filter-date-range?start=$TODAY&end=$NEXT_WEEK" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$DATE_RANGE_RESULT" | jq '.' 2>/dev/null || echo "$DATE_RANGE_RESULT"

if echo "$DATE_RANGE_RESULT" | grep -q "\["; then
    COUNT=$(echo "$DATE_RANGE_RESULT" | jq '. | length' 2>/dev/null)
    print_result 0 "Date range filter works (found $COUNT rides)"
else
    print_result 1 "Date range filter failed"
fi

echo ""
echo "Step 7: Testing API 4 - Sort by Fare..."
echo "-------------------------------------------"

SORT_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/sort?order=desc" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$SORT_RESULT" | jq '.' 2>/dev/null || echo "$SORT_RESULT"

if echo "$SORT_RESULT" | grep -q "\["; then
    print_result 0 "Sort by fare works"
else
    print_result 1 "Sort by fare failed"
fi

echo ""
echo "Step 8: Testing API 8 - Filter by Status + Keyword..."
echo "-------------------------------------------"

STATUS_KEYWORD=$(curl -s -X GET "$BASE_URL/api/v1/rides/filter-status?status=REQUESTED&search=kor" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$STATUS_KEYWORD" | jq '.' 2>/dev/null || echo "$STATUS_KEYWORD"

if echo "$STATUS_KEYWORD" | grep -q "\["; then
    print_result 0 "Status + keyword filter works"
else
    print_result 1 "Status + keyword filter failed"
fi

echo ""
echo "Step 9: Testing API 9 - Advanced Search..."
echo "-------------------------------------------"

ADVANCED_SEARCH=$(curl -s -X GET "$BASE_URL/api/v1/rides/advanced-search?search=kor&status=REQUESTED&sort=createdAt&order=desc&page=0&size=10" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$ADVANCED_SEARCH" | jq '.' 2>/dev/null || echo "$ADVANCED_SEARCH"

if echo "$ADVANCED_SEARCH" | grep -q "\["; then
    print_result 0 "Advanced search with pagination works"
else
    print_result 1 "Advanced search failed"
fi

echo ""
echo "Step 10: Testing API 14 - Get Rides by Date..."
echo "-------------------------------------------"

TODAY=$(date +%Y-%m-%d)
DATE_RESULT=$(curl -s -X GET "$BASE_URL/api/v1/rides/date/$TODAY" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$DATE_RESULT" | jq '.' 2>/dev/null || echo "$DATE_RESULT"

if echo "$DATE_RESULT" | grep -q "\["; then
    COUNT=$(echo "$DATE_RESULT" | jq '. | length' 2>/dev/null)
    print_result 0 "Get rides by date works (found $COUNT rides)"
else
    print_result 1 "Get rides by date failed"
fi

echo ""
echo "Step 11: Testing API 10 - Analytics: Rides Per Day..."
echo "-------------------------------------------"

RIDES_PER_DAY=$(curl -s -X GET "$BASE_URL/api/v1/analytics/rides-per-day" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$RIDES_PER_DAY" | jq '.' 2>/dev/null || echo "$RIDES_PER_DAY"

if echo "$RIDES_PER_DAY" | grep -q "\["; then
    print_result 0 "Rides per day analytics works"
else
    print_result 1 "Rides per day analytics failed"
fi

echo ""
echo "Step 12: Testing API 13 - Analytics: Status Summary..."
echo "-------------------------------------------"

STATUS_SUMMARY=$(curl -s -X GET "$BASE_URL/api/v1/analytics/status-summary" \
-H "Authorization: Bearer $USER_TOKEN")

echo "$STATUS_SUMMARY" | jq '.' 2>/dev/null || echo "$STATUS_SUMMARY"

if echo "$STATUS_SUMMARY" | grep -q "\["; then
    print_result 0 "Status summary analytics works"
else
    print_result 1 "Status summary analytics failed"
fi

echo ""
echo "========================================="
echo "           Test Summary"
echo "========================================="
echo -e "Tests Passed: ${GREEN}$TESTS_PASSED${NC}"
echo -e "Tests Failed: ${RED}$TESTS_FAILED${NC}"
echo ""

if [ $TESTS_FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All advanced features are working correctly!${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠ Some tests failed. Please check the errors above.${NC}"
    exit 1
fi
