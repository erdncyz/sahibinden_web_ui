#!/bin/bash

# Start Appium server in background
echo "Starting Appium server on port $APPIUM_PORT..."
appium --port $APPIUM_PORT --log-level info &
APPIUM_PID=$!

# Wait for Appium to start
sleep 10

# Start the Spring Boot application
echo "Starting Spring Boot application on port $APP_PORT..."
java $JAVA_OPTS -jar app.jar &
APP_PID=$!

# Function to handle shutdown
shutdown() {
    echo "Shutting down services..."
    kill $APP_PID $APPIUM_PID
    wait
    exit 0
}

# Set up signal handlers
trap shutdown SIGTERM SIGINT

# Wait for processes
wait $APP_PID
