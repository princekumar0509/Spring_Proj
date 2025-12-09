# Advanced API Documentation - RideShare Backend

## 🚀 New Features Added

This document describes the **14 advanced APIs** added to the RideShare backend, covering:
- Advanced MongoDB queries (OR, AND, Range, Regex)
- Sorting and Pagination
- MongoDB Aggregation Pipelines
- Analytics and Reporting

---

## 📊 API Summary Table

| No | Endpoint | Method | Purpose | MongoDB Concepts |
|----|----------|--------|---------|------------------|
| 1 | `/api/v1/rides/search` | GET | Search by keyword | OR + Regex + Case-insensitive |
| 2 | `/api/v1/rides/filter-distance` | GET | Filter by distance range | Comparison (gte/lte) |
| 3 | `/api/v1/rides/filter-date-range` | GET | Filter by date range | Date comparison + AND |
| 4 | `/api/v1/rides/sort` | GET | Sort by fare | Sorting |
| 5 | `/api/v1/rides/user/{userId}` | GET | All rides for user | Equality filter |
| 6 | `/api/v1/rides/user/{userId}/status/{status}` | GET | User rides by status | AND criteria |
| 7 | `/api/v1/driver/{driverId}/active-rides` | GET | Driver's active rides | Equality + Status filter |
| 8 | `/api/v1/rides/filter-status` | GET | Status + keyword filter | AND + OR combination |
| 9 | `/api/v1/rides/advanced-search` | GET | Multi-criteria search | Pagination + Sorting + Filters |
| 10 | `/api/v1/analytics/rides-per-day` | GET | Rides grouped by date | Aggregation: group + sort |
| 11 | `/api/v1/analytics/driver/{id}/summary` | GET | Driver statistics | Aggregation: match + group + project |
| 12 | `/api/v1/analytics/user/{id}/spending` | GET | User spending report | Aggregation: match + group |
| 13 | `/api/v1/analytics/status-summary` | GET | Status distribution | Aggregation: group by status |
| 14 | `/api/v1/rides/date/{date}` | GET | Rides on specific date | Date equality |

---

## 📝 Detailed API Documentation

### API 1: Search Rides by Keyword

**Endpoint:** `GET /api/v1/rides/search?text={keyword}`

**Purpose:** Search rides where pickup OR drop location contains the keyword

**MongoDB Query:** OR query + Regex + Case-insensitive matching

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
[
  {
    "id": "123",
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    "status": "REQUESTED",
    ...
  }
]
```

**MongoDB Logic:**
```javascript
{
  $or: [
    { pickupLocation: { $regex: "kor", $options: "i" } },
    { dropLocation: { $regex: "kor", $options: "i" } }
  ]
}
```

---

### API 2: Filter Rides by Distance Range

**Endpoint:** `GET /api/v1/rides/filter-distance?min={min}&max={max}`

**Purpose:** Get rides within a distance range (in kilometers)

**MongoDB Query:** Range filter using `$gte` and `$lte`

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/filter-distance?min=2&max=10" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**MongoDB Logic:**
```javascript
{
  distanceKm: { $gte: 2, $lte: 10 }
}
```

---

### API 3: Filter Rides by Date Range

**Endpoint:** `GET /api/v1/rides/filter-date-range?start={date}&end={date}`

**Purpose:** Get rides between two dates

**Date Format:** `YYYY-MM-DD` (e.g., 2025-01-01)

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/filter-date-range?start=2025-01-01&end=2025-01-31" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**MongoDB Logic:**
```javascript
{
  createdDate: { $gte: "2025-01-01", $lte: "2025-01-31" }
}
```

---

### API 4: Sort Rides by Fare

**Endpoint:** `GET /api/v1/rides/sort?order={asc|desc}`

**Purpose:** Sort all rides by fare amount

**Parameters:**
- `order`: `asc` (ascending) or `desc` (descending)

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/sort?order=desc" \
-H "Authorization: Bearer YOUR_TOKEN"
```

---

### API 5: Get Rides for Specific User

**Endpoint:** `GET /api/v1/rides/user/{userId}`

**Purpose:** Get all rides requested by a specific user

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/user/USER_ID" \
-H "Authorization: Bearer YOUR_TOKEN"
```

---

### API 6: Get User Rides by Status

**Endpoint:** `GET /api/v1/rides/user/{userId}/status/{status}`

**Purpose:** Get rides for a user filtered by status

**Statuses:** REQUESTED, ACCEPTED, COMPLETED, CANCELLED

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/user/USER_ID/status/COMPLETED" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**MongoDB Logic:**
```javascript
{
  userId: "USER_ID",
  status: "COMPLETED"
}
```

---

### API 7: Get Driver's Active Rides

**Endpoint:** `GET /api/v1/driver/{driverId}/active-rides`

**Purpose:** Get all active rides (REQUESTED or ACCEPTED) for a driver

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/driver/DRIVER_ID/active-rides" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**MongoDB Logic:**
```javascript
{
  driverId: "DRIVER_ID",
  status: { $in: ["REQUESTED", "ACCEPTED"] }
}
```

---

### API 8: Filter by Status AND Keyword

**Endpoint:** `GET /api/v1/rides/filter-status?status={status}&search={keyword}`

**Purpose:** Combine status filter with keyword search

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/filter-status?status=COMPLETED&search=kor" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**MongoDB Logic:**
```javascript
{
  status: "COMPLETED",
  $or: [
    { pickupLocation: { $regex: "kor", $options: "i" } },
    { dropLocation: { $regex: "kor", $options: "i" } }
  ]
}
```

---

### API 9: Advanced Search with Pagination

**Endpoint:** `GET /api/v1/rides/advanced-search`

**Purpose:** Multi-criteria search with sorting and pagination

**Parameters:**
- `search` (optional): Keyword to search in pickup/drop
- `status` (optional): Filter by status
- `sort` (optional, default: createdAt): Field to sort by
- `order` (optional, default: desc): asc or desc
- `page` (optional, default: 0): Page number
- `size` (optional, default: 10): Results per page

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/advanced-search?search=kor&status=REQUESTED&sort=fareAmount&order=asc&page=0&size=10" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Features:**
- ✅ Keyword search (OR query)
- ✅ Status filter
- ✅ Custom sorting
- ✅ Pagination support

---

### API 10: Rides Per Day (Analytics)

**Endpoint:** `GET /api/v1/analytics/rides-per-day`

**Purpose:** Get count of rides grouped by date

**MongoDB Aggregation:** Group + Sort

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/analytics/rides-per-day" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
[
  {
    "date": "2025-01-20",
    "count": 15
  },
  {
    "date": "2025-01-19",
    "count": 12
  }
]
```

**Aggregation Pipeline:**
```javascript
[
  { $group: { _id: "$createdDate", rideCount: { $sum: 1 } } },
  { $project: { date: "$_id", count: "$rideCount", _id: 0 } },
  { $sort: { date: -1 } }
]
```

---

### API 11: Driver Summary (Analytics)

**Endpoint:** `GET /api/v1/analytics/driver/{driverId}/summary`

**Purpose:** Get comprehensive statistics for a driver

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/analytics/driver/DRIVER_ID/summary" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
{
  "totalRides": 50,
  "completedRides": 45,
  "cancelledRides": 5,
  "avgDistance": 8.5,
  "totalFare": 2250.0
}
```

**Aggregation Pipeline:**
```javascript
[
  { $match: { driverId: "DRIVER_ID" } },
  {
    $group: {
      _id: null,
      totalRides: { $sum: 1 },
      completedRides: { $sum: { $cond: [{ $eq: ["$status", "COMPLETED"] }, 1, 0] } },
      cancelledRides: { $sum: { $cond: [{ $eq: ["$status", "CANCELLED"] }, 1, 0] } },
      avgDistance: { $avg: "$distanceKm" },
      totalFare: { $sum: "$fareAmount" }
    }
  }
]
```

---

### API 12: User Spending (Analytics)

**Endpoint:** `GET /api/v1/analytics/user/{userId}/spending`

**Purpose:** Get total spending and completed rides for a user

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/analytics/user/USER_ID/spending" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
{
  "totalSpent": 1500.0,
  "totalCompletedRides": 30
}
```

**Aggregation Pipeline:**
```javascript
[
  { $match: { userId: "USER_ID", status: "COMPLETED" } },
  {
    $group: {
      _id: null,
      totalSpent: { $sum: "$fareAmount" },
      totalCompletedRides: { $sum: 1 }
    }
  }
]
```

---

### API 13: Status Summary (Analytics)

**Endpoint:** `GET /api/v1/analytics/status-summary`

**Purpose:** Get count of rides grouped by status

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/analytics/status-summary" \
-H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
[
  {
    "status": "COMPLETED",
    "count": 150
  },
  {
    "status": "ACCEPTED",
    "count": 20
  },
  {
    "status": "REQUESTED",
    "count": 10
  }
]
```

---

### API 14: Get Rides by Specific Date

**Endpoint:** `GET /api/v1/rides/date/{date}`

**Purpose:** Get all rides on a specific date

**Date Format:** `YYYY-MM-DD`

**Example:**
```bash
curl -X GET "http://localhost:8081/api/v1/rides/date/2025-01-20" \
-H "Authorization: Bearer YOUR_TOKEN"
```

---

## 🔑 MongoDB Concepts Covered

### 1. **OR Queries**
```java
Criteria criteria = new Criteria().orOperator(
    Criteria.where("pickupLocation").regex(text, "i"),
    Criteria.where("dropLocation").regex(text, "i")
);
```

### 2. **Range Filters (gte/lte)**
```java
Criteria criteria = Criteria.where("distanceKm")
    .gte(minDistance)
    .lte(maxDistance);
```

### 3. **AND Criteria**
```java
Criteria criteria = Criteria.where("userId").is(userId)
    .and("status").is(status);
```

### 4. **Regex with Case-Insensitive**
```java
Criteria.where("pickupLocation").regex(text, "i")
```

### 5. **Sorting**
```java
query.with(Sort.by(Sort.Direction.DESC, "fareAmount"));
```

### 6. **Pagination**
```java
Pageable pageable = PageRequest.of(page, size);
query.with(pageable);
```

### 7. **Aggregation: Group**
```java
GroupOperation group = group("createdDate")
    .count().as("rideCount");
```

### 8. **Aggregation: Match + Group**
```java
MatchOperation match = match(Criteria.where("driverId").is(driverId));
GroupOperation group = group()
    .sum("fareAmount").as("totalFare")
    .count().as("totalRides");
```

### 9. **Conditional Aggregation**
```java
.sum(ConditionalOperators.when(Criteria.where("status").is("COMPLETED"))
    .then(1).otherwise(0)).as("completedRides")
```

---

## 🎯 Testing Examples

### Test Scenario 1: Search for rides in Koramangala
```bash
# Should return rides where pickup OR drop contains "kor"
curl "http://localhost:8081/api/v1/rides/search?text=kor" \
-H "Authorization: Bearer TOKEN"
```

### Test Scenario 2: Find rides between 5-15 km
```bash
curl "http://localhost:8081/api/v1/rides/filter-distance?min=5&max=15" \
-H "Authorization: Bearer TOKEN"
```

### Test Scenario 3: Get rides for January 2025
```bash
curl "http://localhost:8081/api/v1/rides/filter-date-range?start=2025-01-01&end=2025-01-31" \
-H "Authorization: Bearer TOKEN"
```

### Test Scenario 4: Get driver performance
```bash
curl "http://localhost:8081/api/v1/analytics/driver/DRIVER_ID/summary" \
-H "Authorization: Bearer TOKEN"
```

---

## 📊 New Ride Model Fields

The Ride model now includes:

| Field | Type | Description |
|-------|------|-------------|
| `id` | String | Unique identifier |
| `userId` | String | Passenger ID |
| `driverId` | String | Driver ID (nullable) |
| `pickupLocation` | String | Pickup address |
| `dropLocation` | String | Drop address |
| `status` | String | REQUESTED, ACCEPTED, COMPLETED, CANCELLED |
| `createdAt` | LocalDateTime | Timestamp with time |
| `createdDate` | LocalDate | Date only (for date-based queries) |
| `distanceKm` | Double | Distance in kilometers |
| `fareAmount` | Double | Fare amount |

---

## 🚀 Summary

You now have:
- ✅ 14 advanced APIs
- ✅ Complex MongoDB queries (OR, AND, Regex, Range)
- ✅ Sorting and Pagination
- ✅ MongoDB Aggregation Pipelines
- ✅ Analytics and Reporting features
- ✅ Production-ready search functionality

**Total APIs in Application:** 25+ endpoints covering authentication, ride management, search/filter, and analytics!
