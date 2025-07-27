#!/bin/bash

echo "=== JSON Server Monitor Demo ==="
echo

# Create the json_files directory
mkdir -p json_files

echo "1. Starting test server in background..."
python3 test_server.py &
SERVER_PID=$!
echo "   Test server started (PID: $SERVER_PID)"
echo "   Server URL: http://localhost:8080/api/data.json"
echo

# Wait a moment for server to start
sleep 2

echo "2. Starting Java JSON Monitor..."
echo "   - Monitoring server: http://localhost:8080/api/data.json"
echo "   - Watching directory: ./json_files"
echo "   - The application will fetch JSON from server and process any JSON files you add to ./json_files"
echo

echo "3. To test file monitoring, try:"
echo "   cp sample_data.json json_files/test1.json"
echo

echo "4. Press Ctrl+C to stop the demo"
echo

# Start the Java application
java -cp target/json-server-monitor-1.0.0.jar com.example.JsonServerMonitor

# Cleanup when script exits
trap "kill $SERVER_PID 2>/dev/null" EXIT