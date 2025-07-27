# JSON Server Monitor

A Java application that automatically monitors a server for JSON data and processes JSON files as they become available. The application provides two main functionalities:

1. **Server Monitoring**: Continuously polls a server endpoint for JSON data
2. **File Watching**: Monitors a directory for new JSON files and processes them automatically

## Features

- ✅ **Real-time Server Monitoring**: Polls server endpoints every 5 seconds for JSON data
- ✅ **File System Watching**: Monitors directories for new JSON files
- ✅ **Automatic JSON Processing**: Calls a dedicated parse method when JSON is detected
- ✅ **Robust Error Handling**: Gracefully handles server downtime and file system errors
- ✅ **Configurable**: Server URL and watch directory can be customized
- ✅ **Logging**: Comprehensive logging with SLF4J
- ✅ **Graceful Shutdown**: Properly cleans up resources on application exit

## Architecture

The application consists of three main components:

### 1. JsonParser
- **Purpose**: Processes JSON content and extracts meaningful data
- **Key Method**: `parse(String jsonContent)` - The main parsing method
- **Features**: 
  - Handles both JSON strings and file paths
  - Robust error handling for malformed JSON
  - Extensible processing logic

### 2. ServerMonitor
- **Purpose**: Monitors server endpoints and file system for JSON data
- **Features**:
  - HTTP client for server communication
  - File system watcher for directory monitoring
  - Multi-threaded execution for concurrent monitoring
  - Automatic retry logic for server connectivity

### 3. JsonServerMonitor (Main Class)
- **Purpose**: Entry point and configuration management
- **Features**:
  - Command-line argument parsing
  - Environment variable support
  - Graceful shutdown handling

## Prerequisites

- Java 11 or higher
- Maven 3.6+ (for building)
- Python 3.6+ (for running the test server)

## Building the Application

```bash
# Clone or download the project
cd /path/to/project

# Build with Maven
mvn clean compile

# Create executable JAR
mvn package
```

## Running the Application

### Basic Usage

```bash
# Run with default settings
mvn exec:java

# Or with custom server URL
mvn exec:java -Dexec.args="http://localhost:8080/api/data.json"

# Or with custom server URL and watch directory
mvn exec:java -Dexec.args="http://localhost:8080/api/data.json ./my_json_files"
```

### Using the JAR file

```bash
# After building with 'mvn package'
java -jar target/json-server-monitor-1.0.0.jar

# With custom parameters
java -jar target/json-server-monitor-1.0.0.jar http://localhost:8080/api/data.json ./json_files
```

### Environment Variables

You can also configure the application using environment variables:

```bash
export JSON_SERVER_URL="http://localhost:8080/api/data.json"
export JSON_WATCH_DIRECTORY="./json_files"
mvn exec:java
```

## Testing the Application

### 1. Start the Test Server

The project includes a Python test server that serves dynamic JSON data:

```bash
# Make the test server executable
chmod +x test_server.py

# Start the test server
python3 test_server.py
```

The test server will start on port 8080 and provide:
- Web interface at: `http://localhost:8080`
- JSON endpoint at: `http://localhost:8080/api/data.json`

### 2. Run the Java Application

In a new terminal:

```bash
# Run the application to monitor the test server
mvn exec:java -Dexec.args="http://localhost:8080/api/data.json"
```

### 3. Test File Monitoring

While the application is running, you can test file monitoring:

```bash
# Copy the sample JSON file to the watch directory
mkdir -p json_files
cp sample_data.json json_files/test1.json

# The application should automatically detect and process the file
```

## Configuration

### Default Settings

- **Server URL**: `http://localhost:8080/api/data.json`
- **Watch Directory**: `./json_files`
- **Polling Interval**: 5 seconds
- **Log Level**: INFO (DEBUG for com.example package)

### Customizing the JsonParser

To customize how JSON data is processed, modify the `processJsonData` method in the `JsonParser` class:

```java
private void processJsonData(JsonNode rootNode) {
    // Add your custom logic here
    // Examples:
    // - Validate specific fields
    // - Transform data format
    // - Save to database
    // - Send notifications
    // - Generate reports
}
```

### Customizing Server Polling

To change the polling interval, modify the `startServerPolling` method in `ServerMonitor`:

```java
scheduler.scheduleWithFixedDelay(() -> {
    // ... polling logic
}, 0, 10, TimeUnit.SECONDS); // Change from 5 to 10 seconds
```

## Application Behavior

### Server Monitoring
1. The application polls the configured server endpoint every 5 seconds
2. When JSON data is available (HTTP 200), it calls `JsonParser.parse()`
3. Handles various HTTP status codes gracefully:
   - 200: Success - processes the JSON
   - 404: Not Found - logs debug message (server may not have data yet)
   - 500+: Server Error - logs warning
   - Connection failures: Logs debug message (server may be down)

### File Monitoring
1. Watches the specified directory for file creation and modification events
2. Only processes files with `.json` extension
3. Waits 500ms after file detection to ensure complete file write
4. Calls `JsonParser.parseFile()` for each detected JSON file

### Error Handling
- **Network Issues**: Continues monitoring, logs connection failures
- **Malformed JSON**: Logs error, continues processing other files/requests
- **File System Issues**: Logs errors, continues monitoring
- **Unexpected Exceptions**: Logs with full stack trace, continues operation

## Logging

The application uses SLF4J with a simple logger. Log messages include:

- **INFO**: General application flow, successful operations
- **DEBUG**: Detailed monitoring information, polling attempts
- **WARN**: Non-critical issues, failed parsing attempts
- **ERROR**: Critical errors with full stack traces

### Log Output Example

```
2024-01-15 10:30:15 [JsonServerMonitor] Starting JSON Server Monitor Application...
2024-01-15 10:30:15 [JsonServerMonitor] Configuration:
2024-01-15 10:30:15 [JsonServerMonitor]   Server URL: http://localhost:8080/api/data.json
2024-01-15 10:30:15 [JsonServerMonitor]   Watch Directory: ./json_files
2024-01-15 10:30:15 [ServerMonitor] Starting server monitoring...
2024-01-15 10:30:15 [ServerMonitor] Created watch directory: ./json_files
2024-01-15 10:30:15 [ServerMonitor] Started watching directory: ./json_files
2024-01-15 10:30:16 [ServerMonitor] Fetched JSON from server: http://localhost:8080/api/data.json
2024-01-15 10:30:16 [JsonParser] Starting to parse JSON content...
2024-01-15 10:30:16 [JsonParser] Processing JSON data...
2024-01-15 10:30:16 [JsonParser] Field: id = 1705315816
2024-01-15 10:30:16 [JsonParser] Field: name = "Dynamic Server Data"
```

## Extending the Application

### Adding Custom JSON Processing

1. Modify the `JsonParser.processJsonData()` method
2. Add additional parsing methods for specific JSON structures
3. Implement custom validation logic
4. Add database connectivity or external API calls

### Adding New Monitoring Sources

1. Extend the `ServerMonitor` class
2. Add additional polling methods for different endpoints
3. Implement WebSocket monitoring for real-time updates
4. Add support for different data formats (XML, CSV, etc.)

### Adding Notifications

```java
// Example: Add email notifications in JsonParser
private void sendNotification(String message) {
    // Implement email/SMS/webhook notifications
    logger.info("Notification sent: {}", message);
}
```

## Troubleshooting

### Common Issues

1. **Server Connection Failed**
   - Verify the server URL is correct
   - Check if the server is running
   - Verify network connectivity

2. **Files Not Being Detected**
   - Ensure the watch directory exists and is accessible
   - Check file permissions
   - Verify files have `.json` extension

3. **JSON Parsing Errors**
   - Validate JSON format using online tools
   - Check for UTF-8 encoding issues
   - Review application logs for specific error messages

4. **Application Won't Stop**
   - Use Ctrl+C to trigger graceful shutdown
   - Check for hanging threads in logs
   - Force kill if necessary: `kill -9 <process_id>`

### Performance Considerations

- **Memory Usage**: Large JSON files are loaded into memory completely
- **Polling Frequency**: Higher frequency increases server load
- **File System**: Watching large directories may impact performance
- **Thread Management**: Application uses a thread pool with 2 threads

## License

This project is provided as-is for educational and development purposes.

## Contributing

Feel free to extend and modify this application according to your needs. Common improvements include:

- Adding configuration files (YAML/Properties)
- Implementing database persistence
- Adding REST API endpoints
- Creating a web-based dashboard
- Adding metrics and monitoring
- Implementing clustering support