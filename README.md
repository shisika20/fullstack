# Java Syslog Server Configuration

A comprehensive Java application demonstrating how to configure and forward logs to a syslog server using multiple approaches.

## Overview

This project provides a complete implementation for integrating syslog logging into Java applications. It supports multiple protocols (UDP, TCP), different syslog formats (RFC3164, RFC5424), and various configuration methods.

## Features

- **Multiple Protocol Support**: UDP, TCP, and TLS
- **Flexible Configuration**: Programmatic, XML-based (Logback), and properties-based configuration
- **Standard Compliance**: Supports RFC3164 and RFC5424 syslog formats
- **Easy Integration**: Simple API for logging at different severity levels
- **Production Ready**: Includes async logging, error handling, and graceful shutdown
- **Framework Support**: Works with Logback, SLF4J, and standalone Syslog4j

## Project Structure

```
.
├── pom.xml
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── syslog
│       │           ├── config
│       │           │   └── SyslogConfiguration.java
│       │           ├── appender
│       │           │   └── SyslogAppender.java
│       │           └── demo
│       │               └── SyslogDemo.java
│       └── resources
│           ├── logback.xml
│           └── application.properties
└── README.md
```

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Access to a syslog server (or use local rsyslog/syslog-ng)

## Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd fullstack
```

2. Build the project:
```bash
mvn clean install
```

3. Run the demo:
```bash
mvn exec:java -Dexec.mainClass="com.syslog.demo.SyslogDemo"
```

## Configuration Methods

### Method 1: Programmatic Configuration (Recommended for Custom Use)

```java
import com.syslog.config.SyslogConfiguration;
import com.syslog.appender.SyslogAppender;

// Using Builder pattern
SyslogConfiguration config = new SyslogConfiguration.Builder()
    .syslogHost("192.168.1.100")
    .syslogPort(514)
    .protocol("UDP")
    .facility("LOCAL0")
    .appName("MyApp")
    .messageFormat("RFC5424")
    .build();

// Create appender and start logging
SyslogAppender appender = new SyslogAppender(config);
appender.info("Application started");
appender.error("An error occurred");
appender.shutdown();
```

### Method 2: Logback XML Configuration (Recommended for Production)

Edit `src/main/resources/logback.xml`:

```xml
<appender name="SYSLOG_UDP" class="ch.qos.logback.classic.net.SyslogAppender">
    <syslogHost>your-syslog-server.com</syslogHost>
    <port>514</port>
    <facility>USER</facility>
    <suffixPattern>[%thread] %logger %msg</suffixPattern>
</appender>

<root level="INFO">
    <appender-ref ref="SYSLOG_UDP"/>
</root>
```

Then use standard SLF4J logging:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

Logger logger = LoggerFactory.getLogger(MyClass.class);
logger.info("This will be sent to syslog");
```

### Method 3: Properties-based Configuration

Edit `src/main/resources/application.properties`:

```properties
syslog.host=your-syslog-server.com
syslog.port=514
syslog.protocol=UDP
syslog.facility=USER
syslog.appName=MyJavaApp
```

Load in your application:

```java
SyslogConfiguration config = new SyslogConfiguration();
config.setSyslogHost(properties.getProperty("syslog.host"));
config.setSyslogPort(Integer.parseInt(properties.getProperty("syslog.port")));
// ... configure other properties

SyslogAppender appender = new SyslogAppender(config);
```

## Supported Protocols

### UDP (User Datagram Protocol)
- **Port**: 514 (default)
- **Pros**: Fast, low overhead
- **Cons**: No delivery guarantee
- **Use Case**: High-volume logging where occasional message loss is acceptable

```java
.protocol("UDP")
.syslogPort(514)
```

### TCP (Transmission Control Protocol)
- **Port**: 514 or 6514 (for TLS)
- **Pros**: Reliable delivery, connection-oriented
- **Cons**: Slightly higher overhead
- **Use Case**: Production environments requiring guaranteed delivery

```java
.protocol("TCP")
.syslogPort(6514)
```

## Syslog Facilities

Facilities help categorize log messages:

- `USER` - User-level messages (default)
- `LOCAL0` to `LOCAL7` - Custom application use
- `DAEMON` - System daemons
- `SYSLOG` - Syslog internal messages
- `AUTH` - Security/authorization messages

```java
.facility("LOCAL0")
```

## Log Levels

The appender supports standard syslog severity levels:

- `DEBUG` - Debug-level messages
- `INFO` - Informational messages
- `WARN` - Warning messages
- `ERROR` - Error messages
- `CRITICAL` - Critical conditions

```java
appender.debug("Debug message");
appender.info("Info message");
appender.warn("Warning message");
appender.error("Error message");
appender.critical("Critical message");
```

## Testing Locally

### Option 1: Using rsyslog (Linux/Mac)

1. Install rsyslog:
```bash
# Ubuntu/Debian
sudo apt-get install rsyslog

# macOS
brew install rsyslog
```

2. Configure rsyslog to accept remote logs:
```bash
# Edit /etc/rsyslog.conf
sudo nano /etc/rsyslog.conf

# Uncomment these lines:
module(load="imudp")
input(type="imudp" port="514")
```

3. Restart rsyslog:
```bash
sudo systemctl restart rsyslog
```

4. View logs:
```bash
tail -f /var/log/syslog
```

### Option 2: Using Docker (All Platforms)

```bash
# Run a syslog server in Docker
docker run -d -p 514:514/udp -p 514:514/tcp \
  --name syslog-server \
  balabit/syslog-ng:latest

# View logs
docker logs -f syslog-server
```

## Production Deployment

### Security Considerations

1. **Use TLS for production**:
```java
.protocol("TCP")
.syslogPort(6514) // Standard TLS port
```

2. **Restrict network access**:
- Configure firewall rules to allow only application servers
- Use VPN or private networks for syslog traffic

3. **Validate configuration**:
```java
if (!appender.isInitialized()) {
    // Handle initialization failure
}
```

### Performance Optimization

1. **Use async logging**:
```xml
<appender name="ASYNC_SYSLOG" class="ch.qos.logback.classic.AsyncAppender">
    <appender-ref ref="SYSLOG_UDP"/>
    <queueSize>512</queueSize>
</appender>
```

2. **Batch messages** when possible
3. **Set appropriate log levels** (INFO or WARN in production)

### High Availability

1. **Multiple syslog servers**:
```java
// Primary server
SyslogAppender primary = new SyslogAppender(primaryConfig);

// Fallback server
SyslogAppender fallback = new SyslogAppender(fallbackConfig);
```

2. **Local file backup**:
```xml
<appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <!-- Configuration -->
</appender>
```

## Troubleshooting

### Logs not appearing on syslog server

1. **Check connectivity**:
```bash
telnet your-syslog-server 514
nc -u your-syslog-server 514
```

2. **Verify firewall rules**:
```bash
sudo ufw status
sudo iptables -L
```

3. **Check syslog server is listening**:
```bash
sudo netstat -tulpn | grep 514
```

4. **Enable debug logging**:
```java
config.setIncludeCallerData(true);
```

### Connection timeout

- Increase timeout in configuration
- Check network latency
- Consider using UDP instead of TCP for high-latency networks

### Message truncation

- Increase `maxMessageLength` in Syslog4j configuration
- Split large messages into multiple log entries

## Examples

See `src/main/java/com/syslog/demo/SyslogDemo.java` for complete examples:

1. Default configuration
2. Custom configuration with Builder
3. Production configuration with TCP
4. Loading from properties

## Dependencies

- **SLF4J**: Simple Logging Facade for Java
- **Logback**: Logging framework
- **Syslog4j**: Syslog protocol implementation
- **Papertrail Logback Syslog**: Enhanced syslog appender

## License

This project is provided as-is for educational and commercial use.

## Additional Resources

- [RFC 5424 - The Syslog Protocol](https://tools.ietf.org/html/rfc5424)
- [RFC 3164 - The BSD Syslog Protocol](https://tools.ietf.org/html/rfc3164)
- [Logback Documentation](http://logback.qos.ch/documentation.html)
- [Syslog4j Documentation](https://github.com/syslog4j/syslog4j)

## Support

For issues, questions, or contributions, please open an issue in the repository.
