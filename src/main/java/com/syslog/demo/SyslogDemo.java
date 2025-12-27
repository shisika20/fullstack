package com.syslog.demo;

import com.syslog.config.SyslogConfiguration;
import com.syslog.appender.SyslogAppender;

/**
 * Demo class showing how to configure and use Syslog for forwarding logs
 * to a syslog server from a Java application.
 */
public class SyslogDemo {

    public static void main(String[] args) {
        System.out.println("=== Syslog Configuration Demo ===\n");

        // Example 1: Using default configuration
        System.out.println("Example 1: Default Configuration");
        System.out.println("---------------------------------");
        demoDefaultConfiguration();

        // Example 2: Using custom configuration with Builder pattern
        System.out.println("\nExample 2: Custom Configuration with Builder");
        System.out.println("---------------------------------------------");
        demoCustomConfiguration();

        // Example 3: Production-like configuration
        System.out.println("\nExample 3: Production Configuration");
        System.out.println("------------------------------------");
        demoProductionConfiguration();

        System.out.println("\n=== Demo Complete ===");
    }

    /**
     * Example 1: Using default syslog configuration
     */
    private static void demoDefaultConfiguration() {
        // Create default configuration
        SyslogConfiguration config = new SyslogConfiguration();
        System.out.println("Configuration: " + config);

        // Create syslog appender
        SyslogAppender appender = new SyslogAppender(config);

        // Send sample logs
        if (appender.isInitialized()) {
            appender.info("Application started with default configuration");
            appender.debug("This is a debug message");
            appender.warn("This is a warning message");
            appender.error("This is an error message");

            // Shutdown appender
            appender.shutdown();
        }
    }

    /**
     * Example 2: Using custom configuration with Builder pattern
     */
    private static void demoCustomConfiguration() {
        // Build custom configuration
        SyslogConfiguration config = new SyslogConfiguration.Builder()
                .syslogHost("192.168.1.100")
                .syslogPort(514)
                .protocol("UDP")
                .facility("LOCAL0")
                .appName("MyJavaApp")
                .messageFormat("RFC5424")
                .includeCallerData(true)
                .build();

        System.out.println("Configuration: " + config);

        // Create syslog appender
        SyslogAppender appender = new SyslogAppender(config);

        // Send sample logs
        if (appender.isInitialized()) {
            appender.info("Application started with custom configuration");
            appender.debug("User login attempt from IP: 192.168.1.50");
            appender.info("Database connection established");
            appender.warn("Cache memory usage at 85%");
            appender.error("Failed to process transaction #12345");

            try {
                // Simulate an exception
                throw new RuntimeException("Simulated database connection error");
            } catch (Exception e) {
                appender.error("Critical error occurred", e);
            }

            appender.flush();
            appender.shutdown();
        }
    }

    /**
     * Example 3: Production-like configuration with TCP and structured logging
     */
    private static void demoProductionConfiguration() {
        // Production configuration with TCP for reliability
        SyslogConfiguration config = new SyslogConfiguration.Builder()
                .syslogHost("syslog.production.example.com")
                .syslogPort(6514)
                .protocol("TCP")
                .facility("LOCAL1")
                .appName("ProductionApp")
                .messageFormat("RFC5424")
                .includeCallerData(true)
                .build();

        System.out.println("Configuration: " + config);

        // Create syslog appender
        SyslogAppender appender = new SyslogAppender(config);

        // Simulate production logging
        if (appender.isInitialized()) {
            appender.info("Production application started");
            appender.info("Server health check: OK");
            appender.info("API endpoint /api/users accessed - Response time: 45ms");
            appender.warn("High CPU usage detected: 78%");
            appender.error("Payment gateway timeout - Order #9876");
            appender.critical("Database connection pool exhausted!");

            appender.shutdown();
        }
    }

    /**
     * Example 4: Programmatic configuration from properties
     */
    public static void demoFromProperties() {
        // You can also load configuration from properties file
        SyslogConfiguration config = new SyslogConfiguration();
        config.setSyslogHost(System.getProperty("syslog.host", "localhost"));
        config.setSyslogPort(Integer.parseInt(System.getProperty("syslog.port", "514")));
        config.setProtocol(System.getProperty("syslog.protocol", "UDP"));
        config.setFacility(System.getProperty("syslog.facility", "USER"));
        config.setAppName(System.getProperty("app.name", "JavaApp"));

        SyslogAppender appender = new SyslogAppender(config);

        if (appender.isInitialized()) {
            appender.info("Application configured from system properties");
            appender.shutdown();
        }
    }
}
