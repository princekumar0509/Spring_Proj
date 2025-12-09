# MongoDB Query Concepts - Simple Explanation

## 🎓 Learning Guide for RideShare Advanced Queries

This guide explains all MongoDB concepts used in the RideShare backend in **simple terms**.

---

## 1️⃣ OR Query (API 1: Search)

### **What it does:**
Finds documents where **ANY** of the conditions is true.

### **Real-world example:**
"Find rides where pickup **OR** drop location contains 'Koramangala'"

### **Code:**
```java
Criteria criteria = new Criteria().orOperator(
    Criteria.where("pickupLocation").regex("Koramangala", "i"),
    Criteria.where("dropLocation").regex("Koramangala", "i")
);
```

### **MongoDB equivalent:**
```javascript
{
  $or: [
    { pickupLocation: /Koramangala/i },
    { dropLocation: /Koramangala/i }
  ]
}
```

### **Diagram:**
```
Pickup = "Koramangala"  ✅ Found!
        OR
Drop = "Koramangala"    ✅ Found!
```

---

## 2️⃣ AND Query (API 6: User + Status)

### **What it does:**
Finds documents where **ALL** conditions are true.

### **Real-world example:**
"Find rides where userId = 'ABC' **AND** status = 'COMPLETED'"

### **Code:**
```java
Criteria criteria = Criteria.where("userId").is(userId)
    .and("status").is("COMPLETED");
```

### **MongoDB equivalent:**
```javascript
{
  userId: "ABC",
  status: "COMPLETED"
}
```

### **Diagram:**
```
userId = "ABC"         ✅ Yes
     AND
status = "COMPLETED"   ✅ Yes
     ↓
    Result: Found! ✅
```

---

## 3️⃣ Range Query (API 2: Distance Filter)

### **What it does:**
Finds documents where a number falls within a range.

### **Real-world example:**
"Find rides between 5 km and 15 km"

### **Code:**
```java
Criteria criteria = Criteria.where("distanceKm")
    .gte(5)   // Greater Than or Equal
    .lte(15); // Less Than or Equal
```

### **MongoDB equivalent:**
```javascript
{
  distanceKm: { $gte: 5, $lte: 15 }
}
```

### **Diagram:**
```
     5 km ←──── Range ────→ 15 km

Ride 1: 3 km    ❌ Too small
Ride 2: 7 km    ✅ In range
Ride 3: 10 km   ✅ In range
Ride 4: 20 km   ❌ Too large
```

---

## 4️⃣ Regex (Pattern Matching)

### **What it does:**
Searches for text patterns (like "contains", "starts with", etc.)

### **Real-world example:**
"Find rides where location contains 'kor' (case-insensitive)"

### **Code:**
```java
Criteria.where("pickupLocation").regex("kor", "i")
// "i" = case-insensitive
```

### **MongoDB equivalent:**
```javascript
{ pickupLocation: { $regex: "kor", $options: "i" } }
```

### **Matches:**
- "Koramangala" ✅
- "KORAMANGALA" ✅
- "koramangala" ✅
- "Indiranagar" ❌

---

## 5️⃣ Sorting

### **What it does:**
Arranges results in order (ascending or descending).

### **Real-world example:**
"Sort rides by fare, highest first"

### **Code:**
```java
query.with(Sort.by(Sort.Direction.DESC, "fareAmount"));
```

### **MongoDB equivalent:**
```javascript
db.rides.find().sort({ fareAmount: -1 })
// -1 = descending, 1 = ascending
```

### **Example:**
```
Before:
Ride 1: ₹100
Ride 2: ₹500
Ride 3: ₹250

After sorting (DESC):
Ride 2: ₹500  ⬆️ Highest
Ride 3: ₹250
Ride 1: ₹100  ⬇️ Lowest
```

---

## 6️⃣ Pagination

### **What it does:**
Breaks large result sets into pages.

### **Real-world example:**
"Show 10 rides per page, get page 2"

### **Code:**
```java
Pageable pageable = PageRequest.of(1, 10);
// Page 1 (0-indexed), 10 items per page
query.with(pageable);
```

### **Diagram:**
```
Total: 35 rides

Page 0: Rides 1-10   ◀️ First page
Page 1: Rides 11-20  ◀️ Second page
Page 2: Rides 21-30  ◀️ Third page
Page 3: Rides 31-35  ◀️ Last page
```

---

## 7️⃣ Aggregation: GROUP (API 10: Rides Per Day)

### **What it does:**
Groups documents by a field and performs calculations.

### **Real-world example:**
"Count how many rides happened each day"

### **Code:**
```java
GroupOperation group = group("createdDate")
    .count().as("rideCount");
```

### **MongoDB equivalent:**
```javascript
db.rides.aggregate([
  { $group: { _id: "$createdDate", count: { $sum: 1 } } }
])
```

### **Example:**
```
Input Data:
- 2025-01-20: Ride 1
- 2025-01-20: Ride 2
- 2025-01-20: Ride 3
- 2025-01-21: Ride 4
- 2025-01-21: Ride 5

Output:
{
  "date": "2025-01-20",
  "count": 3
},
{
  "date": "2025-01-21",
  "count": 2
}
```

---

## 8️⃣ Aggregation: MATCH + GROUP (API 11: Driver Summary)

### **What it does:**
Filters documents first, then groups and calculates.

### **Real-world example:**
"Get total rides and earnings for driver 'XYZ'"

### **Pipeline:**
```
Step 1: MATCH
   Filter: driverId = "XYZ"
   ↓
Step 2: GROUP
   Calculate: totalRides, totalFare, avgDistance
```

### **Code:**
```java
MatchOperation match = match(Criteria.where("driverId").is("XYZ"));

GroupOperation group = group()
    .count().as("totalRides")
    .sum("fareAmount").as("totalFare")
    .avg("distanceKm").as("avgDistance");
```

### **Example:**
```
Input (all rides):
Ride 1: driver=XYZ, fare=100, distance=5
Ride 2: driver=ABC, fare=200, distance=10
Ride 3: driver=XYZ, fare=150, distance=8

After MATCH (driver=XYZ):
Ride 1: fare=100, distance=5
Ride 3: fare=150, distance=8

After GROUP:
{
  totalRides: 2,
  totalFare: 250,
  avgDistance: 6.5
}
```

---

## 9️⃣ Conditional Aggregation (API 11)

### **What it does:**
Counts items based on a condition.

### **Real-world example:**
"Count how many rides are COMPLETED vs CANCELLED"

### **Code:**
```java
.sum(ConditionalOperators.when(Criteria.where("status").is("COMPLETED"))
    .then(1)
    .otherwise(0))
    .as("completedRides")
```

### **Logic:**
```
For each ride:
  IF status = "COMPLETED"
    THEN add 1
    ELSE add 0

Total = count of completed rides
```

### **Example:**
```
Ride 1: status=COMPLETED  → count +1 = 1
Ride 2: status=REQUESTED  → count +0 = 1
Ride 3: status=COMPLETED  → count +1 = 2
Ride 4: status=CANCELLED  → count +0 = 2

Result: completedRides = 2
```

---

## 🔟 Combining AND + OR (API 8)

### **What it does:**
Complex queries with multiple conditions.

### **Real-world example:**
"Find COMPLETED rides where location contains 'kor'"

### **Code:**
```java
Criteria searchCriteria = new Criteria().orOperator(
    Criteria.where("pickupLocation").regex("kor", "i"),
    Criteria.where("dropLocation").regex("kor", "i")
);

Criteria criteria = Criteria.where("status").is("COMPLETED")
    .andOperator(searchCriteria);
```

### **Logic:**
```
status = "COMPLETED"
    AND
(pickup contains "kor" OR drop contains "kor")
```

### **Diagram:**
```
┌─────────────────────────────────┐
│   status = "COMPLETED"  ✅      │
│            AND                  │
│   ┌─────────────────────────┐  │
│   │ pickup = "kor"    OR   │  │
│   │ drop = "kor"           │  │
│   └─────────────────────────┘  │
└─────────────────────────────────┘
```

---

## 🎯 Query Complexity Levels

### **Level 1: Simple (Beginner)**
- Equality: `userId = "ABC"`
- Single condition

### **Level 2: Intermediate**
- Range: `distance >= 5 AND distance <= 15`
- OR query: `pickup = "A" OR drop = "A"`
- Sorting

### **Level 3: Advanced**
- AND + OR combination
- Regex patterns
- Pagination

### **Level 4: Expert**
- Aggregation pipelines
- Multi-stage processing
- Conditional aggregations

---

## 📊 Real-World Query Examples

### Example 1: "Find all completed rides for user John in January"
```java
Criteria criteria = Criteria.where("userId").is("john")
    .and("status").is("COMPLETED")
    .and("createdDate").gte(LocalDate.of(2025, 1, 1))
    .and("createdDate").lte(LocalDate.of(2025, 1, 31));
```

### Example 2: "Show top 10 expensive rides"
```java
Query query = new Query();
query.with(Sort.by(Sort.Direction.DESC, "fareAmount"));
query.limit(10);
```

### Example 3: "Search rides near Koramangala, sorted by distance"
```java
Criteria criteria = new Criteria().orOperator(
    Criteria.where("pickupLocation").regex("koramangala", "i"),
    Criteria.where("dropLocation").regex("koramangala", "i")
);
Query query = new Query(criteria);
query.with(Sort.by(Sort.Direction.ASC, "distanceKm"));
```

---

## 🚀 Practice Scenarios

Try to write queries for these:

1. Find rides where fare is above ₹500
2. Find rides requested in the last 7 days
3. Find rides with distance less than 5 km
4. Count total rides per driver
5. Find average fare per day

---

## 📝 Summary

| Concept | Use Case | Difficulty |
|---------|----------|------------|
| Equality | Find by ID, status | ⭐ Easy |
| AND | Multiple conditions | ⭐ Easy |
| OR | Search alternatives | ⭐⭐ Medium |
| Range | Min-Max filters | ⭐⭐ Medium |
| Regex | Text search | ⭐⭐ Medium |
| Sorting | Order results | ⭐ Easy |
| Pagination | Large datasets | ⭐⭐ Medium |
| Group | Counting, summing | ⭐⭐⭐ Hard |
| Aggregation | Complex analytics | ⭐⭐⭐ Hard |
| Conditional | If-then logic | ⭐⭐⭐ Hard |

---

**You now understand all MongoDB query concepts used in the RideShare application!** 🎉
