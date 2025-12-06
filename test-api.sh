#!/bin/bash

# RideShare Backend - Automated API Testing Script
# This script tests all endpoints to verify the application is working correctly

echo "========================================="
echo "  RideShare Backend - API Test Suite"
echo "========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Base URL
BASE_URL="http://localhost:8081"

# Test counter
TESTS_PASSED=0
TESTS_FAILED=0

# Function to print test result
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASSED${NC}: $2"
        ((TESTS_PASSED++))
    else
        echo -e "${RED}✗ FAILED${NC}: $2"
        ((TESTS_FAILED++))
    fi
}

# Function to test endpoint
test_endpoint() {
    local response=$(curl -s -w "\n%{http_code}" "$@")
    local body=$(echo "$response" | head -n -1)
    local status=$(echo "$response" | tail -n 1)

    echo "$body"
    return $status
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
echo "Step 2: Testing User Registration..."
echo "-------------------------------------------"

# Register a user
USER_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "testuser",
  "password": "1234",
  "role": "ROLE_USER"
}')

echo "$USER_RESPONSE" | jq '.' 2>/dev/null || echo "$USER_RESPONSE"

if echo "$USER_RESPONSE" | grep -q "token"; then
    print_result 0 "User registration successful"
    USER_TOKEN=$(echo "$USER_RESPONSE" | jq -r '.token' 2>/dev/null)
    echo "User Token: ${USER_TOKEN:0:20}..."
else
    print_result 1 "User registration failed"
    echo "Response: $USER_RESPONSE"
fi

echo ""
echo "Step 3: Testing Driver Registration..."
echo "-------------------------------------------"

# Register a driver
DRIVER_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "testdriver",
  "password": "abcd",
  "role": "ROLE_DRIVER"
}')

echo "$DRIVER_RESPONSE" | jq '.' 2>/dev/null || echo "$DRIVER_RESPONSE"

if echo "$DRIVER_RESPONSE" | grep -q "token"; then
    print_result 0 "Driver registration successful"
    DRIVER_TOKEN=$(echo "$DRIVER_RESPONSE" | jq -r '.token' 2>/dev/null)
    echo "Driver Token: ${DRIVER_TOKEN:0:20}..."
else
    print_result 1 "Driver registration failed"
    echo "Response: $DRIVER_RESPONSE"
fi

echo ""
echo "Step 4: Testing User Login..."
echo "-------------------------------------------"

# Login as user
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/login \
-H "Content-Type: application/json" \
-d '{
  "username": "testuser",
  "password": "1234"
}')

echo "$LOGIN_RESPONSE" | jq '.' 2>/dev/null || echo "$LOGIN_RESPONSE"

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    print_result 0 "User login successful"
else
    print_result 1 "User login failed"
fi

echo ""
echo "Step 5: Testing Create Ride (User)..."
echo "-------------------------------------------"

if [ -n "$USER_TOKEN" ]; then
    RIDE_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/rides \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
      "pickupLocation": "Koramangala",
      "dropLocation": "Indiranagar"
    }')

    echo "$RIDE_RESPONSE" | jq '.' 2>/dev/null || echo "$RIDE_RESPONSE"

    if echo "$RIDE_RESPONSE" | grep -q "id"; then
        print_result 0 "Ride creation successful"
        RIDE_ID=$(echo "$RIDE_RESPONSE" | jq -r '.id' 2>/dev/null)
        echo "Ride ID: $RIDE_ID"
    else
        print_result 1 "Ride creation failed"
    fi
else
    print_result 1 "Skipped - No user token available"
fi

echo ""
echo "Step 6: Testing View User's Rides..."
echo "-------------------------------------------"

if [ -n "$USER_TOKEN" ]; then
    MY_RIDES=$(curl -s -X GET $BASE_URL/api/v1/user/rides \
    -H "Authorization: Bearer $USER_TOKEN")

    echo "$MY_RIDES" | jq '.' 2>/dev/null || echo "$MY_RIDES"

    if echo "$MY_RIDES" | grep -q "REQUESTED"; then
        print_result 0 "View user rides successful"
    else
        print_result 1 "View user rides failed"
    fi
else
    print_result 1 "Skipped - No user token available"
fi

echo ""
echo "Step 7: Testing View Pending Rides (Driver)..."
echo "-------------------------------------------"

if [ -n "$DRIVER_TOKEN" ]; then
    PENDING_RIDES=$(curl -s -X GET $BASE_URL/api/v1/driver/rides/requests \
    -H "Authorization: Bearer $DRIVER_TOKEN")

    echo "$PENDING_RIDES" | jq '.' 2>/dev/null || echo "$PENDING_RIDES"

    if echo "$PENDING_RIDES" | grep -q "REQUESTED" || echo "$PENDING_RIDES" | grep -q "\[\]"; then
        print_result 0 "View pending rides successful"
    else
        print_result 1 "View pending rides failed"
    fi
else
    print_result 1 "Skipped - No driver token available"
fi

echo ""
echo "Step 8: Testing Accept Ride (Driver)..."
echo "-------------------------------------------"

if [ -n "$DRIVER_TOKEN" ] && [ -n "$RIDE_ID" ]; then
    ACCEPT_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/driver/rides/$RIDE_ID/accept \
    -H "Authorization: Bearer $DRIVER_TOKEN")

    echo "$ACCEPT_RESPONSE" | jq '.' 2>/dev/null || echo "$ACCEPT_RESPONSE"

    if echo "$ACCEPT_RESPONSE" | grep -q "ACCEPTED"; then
        print_result 0 "Accept ride successful"
    else
        print_result 1 "Accept ride failed"
    fi
else
    print_result 1 "Skipped - No driver token or ride ID available"
fi

echo ""
echo "Step 9: Testing Complete Ride (Driver)..."
echo "-------------------------------------------"

if [ -n "$DRIVER_TOKEN" ] && [ -n "$RIDE_ID" ]; then
    COMPLETE_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/rides/$RIDE_ID/complete \
    -H "Authorization: Bearer $DRIVER_TOKEN")

    echo "$COMPLETE_RESPONSE" | jq '.' 2>/dev/null || echo "$COMPLETE_RESPONSE"

    if echo "$COMPLETE_RESPONSE" | grep -q "COMPLETED"; then
        print_result 0 "Complete ride successful"
    else
        print_result 1 "Complete ride failed"
    fi
else
    print_result 1 "Skipped - No driver token or ride ID available"
fi

echo ""
echo "Step 10: Testing Validation Errors..."
echo "-------------------------------------------"

# Test with invalid data (short username)
VALIDATION_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "ab",
  "password": "1234",
  "role": "ROLE_USER"
}')

echo "$VALIDATION_RESPONSE" | jq '.' 2>/dev/null || echo "$VALIDATION_RESPONSE"

if echo "$VALIDATION_RESPONSE" | grep -q "VALIDATION_ERROR" || echo "$VALIDATION_RESPONSE" | grep -q "at least 3"; then
    print_result 0 "Validation error handling works"
else
    print_result 1 "Validation error handling failed"
fi

echo ""
echo "Step 11: Testing Authorization (Negative Test)..."
echo "-------------------------------------------"

# Try to accept ride with user token (should fail)
if [ -n "$USER_TOKEN" ]; then
    UNAUTH_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" -X GET $BASE_URL/api/v1/driver/rides/requests \
    -H "Authorization: Bearer $USER_TOKEN")

    if [ "$UNAUTH_RESPONSE" -eq 403 ]; then
        print_result 0 "Authorization control works (403 Forbidden)"
    else
        print_result 1 "Authorization control failed (Expected 403, got $UNAUTH_RESPONSE)"
    fi
else
    print_result 1 "Skipped - No user token available"
fi

echo ""
echo "========================================="
echo "           Test Summary"
echo "========================================="
echo -e "Tests Passed: ${GREEN}$TESTS_PASSED${NC}"
echo -e "Tests Failed: ${RED}$TESTS_FAILED${NC}"
echo ""

if [ $TESTS_FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All tests passed! Your application is working correctly!${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠ Some tests failed. Please check the errors above.${NC}"
    exit 1
fi
