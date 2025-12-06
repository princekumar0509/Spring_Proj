# Quick Start Guide - RideShare Backend

## Prerequisites Check

### 1. Java ✓
```bash
java -version
# Should show Java 21
```

### 2. MongoDB
```bash
# Check if installed
mongod --version

# Start MongoDB
sudo systemctl start mongod
# OR
sudo systemctl start mongodb

# Verify it's running
sudo systemctl status mongod
```

If MongoDB is not installed:
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install -y mongodb

# OR for newer versions
sudo apt install -y mongodb-org
```

---

## Run the Application

### Option 1: One-Command Start (Recommended)
```bash
./start.sh
```

This script will:
- Check MongoDB status
- Build the application
- Start the application

### Option 2: Manual Start
```bash
# Build
./gradlew clean build -x test

# Run
./gradlew bootRun
```

**Application will start on:** `http://localhost:8081`

---

## Quick Test (5 Minutes)

### Terminal 1: Start the application
```bash
./gradlew bootRun
```

Wait for: "Started DemoApplication in X seconds"

### Terminal 2: Run test commands

**1. Register a user:**
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

Copy the `token` from the response.

**2. Create a ride:**
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer YOUR_TOKEN_HERE" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"A","dropLocation":"B"}'
```

**3. View your rides:**
```bash
curl -X GET http://localhost:8081/api/v1/user/rides \
-H "Authorization: Bearer YOUR_TOKEN_HERE"
```

✓ If all three work, your application is running correctly!

---

## Project Files Overview

| File | Purpose |
|------|---------|
| `README.md` | Complete documentation |
| `TESTING_GUIDE.md` | Detailed testing scenarios |
| `PROJECT_SUMMARY.md` | Project completion checklist |
| `QUICK_START.md` | This file - quick setup |
| `RideShare-Postman-Collection.json` | Postman collection for testing |
| `start.sh` | Automated startup script |

---

## Troubleshooting

### MongoDB not starting
```bash
# Try alternative MongoDB service name
sudo systemctl start mongodb
# OR
sudo systemctl start mongod

# Check logs if it fails
sudo journalctl -u mongod -n 50
```

### Port 8081 already in use
Edit `src/main/resources/application.properties`:
```properties
server.port=8082
```

### Build fails
```bash
# Clean and rebuild
./gradlew clean
./gradlew build -x test
```

### Can't connect to MongoDB
Check `src/main/resources/application.properties`:
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/rideshare
```

---

## Complete Testing

For comprehensive testing with all scenarios, see:
- **[TESTING_GUIDE.md](TESTING_GUIDE.md)**

Or use Postman:
1. Import `RideShare-Postman-Collection.json`
2. Test all endpoints easily

---

## Architecture Overview

```
Request → Controller → Service → Repository → MongoDB
          ↓
      JWT Filter (validates token)
          ↓
      Security Config (checks roles)
          ↓
      Global Exception Handler
```

---

## Key Endpoints

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| `/api/auth/register` | POST | Public | Register user/driver |
| `/api/auth/login` | POST | Public | Login & get token |
| `/api/v1/rides` | POST | USER | Create ride |
| `/api/v1/user/rides` | GET | USER | View my rides |
| `/api/v1/driver/rides/requests` | GET | DRIVER | View pending rides |
| `/api/v1/driver/rides/{id}/accept` | POST | DRIVER | Accept ride |
| `/api/v1/rides/{id}/complete` | POST | USER/DRIVER | Complete ride |

---

## Ready to Submit?

- [x] All code compiled successfully
- [x] All features implemented
- [x] Documentation complete
- [x] Testing guide provided
- [x] Postman collection included
- [x] Clean folder structure
- [x] JWT authentication working
- [x] Validation implemented
- [x] Exception handling complete

**Status: READY FOR SUBMISSION ✓**

---

## Need Help?

1. Check `README.md` for detailed documentation
2. Follow `TESTING_GUIDE.md` for step-by-step testing
3. Review `PROJECT_SUMMARY.md` for feature checklist
4. Check application logs for error messages

---

## What's Next?

After successful testing, you can:
1. Deploy to cloud (Heroku, AWS, etc.)
2. Add MongoDB Atlas for cloud database
3. Add Swagger documentation
4. Implement additional features (payment, ratings, etc.)
5. Add unit and integration tests

**Happy Coding! 🚀**
