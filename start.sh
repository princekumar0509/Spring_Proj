#!/bin/bash

echo "========================================="
echo "   RideShare Backend Startup Script"
echo "========================================="
echo ""

# Check if MongoDB is running
echo "Checking MongoDB status..."
if systemctl is-active --quiet mongod; then
    echo "✓ MongoDB is running"
elif systemctl is-active --quiet mongodb; then
    echo "✓ MongoDB is running"
else
    echo "✗ MongoDB is not running!"
    echo "Please start MongoDB with one of these commands:"
    echo "  sudo systemctl start mongod"
    echo "  OR"
    echo "  sudo systemctl start mongodb"
    echo ""
    read -p "Would you like to try starting MongoDB now? (y/n) " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        sudo systemctl start mongod 2>/dev/null || sudo systemctl start mongodb 2>/dev/null
        if [ $? -eq 0 ]; then
            echo "✓ MongoDB started successfully"
        else
            echo "✗ Failed to start MongoDB. Please start it manually."
            exit 1
        fi
    else
        echo "Please start MongoDB manually before running the application."
        exit 1
    fi
fi

echo ""
echo "Building the application..."
./gradlew clean build -x test

if [ $? -eq 0 ]; then
    echo ""
    echo "✓ Build successful!"
    echo ""
    echo "Starting the application..."
    echo "========================================="
    echo ""
    ./gradlew bootRun
else
    echo ""
    echo "✗ Build failed. Please check the errors above."
    exit 1
fi
