package com.syslog.appender;

import com.syslog.config.SyslogConfiguration;
import org.productivity.java.syslog4j.Syslog;
import org.productivity.java.syslog4j.SyslogIF;
import org.productivity.java.syslog4j.SyslogRuntimeException;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Custom Syslog Appender for forwarding application logs to a syslog server.
 * This class provides a simple interface to send log messages to a configured syslog server.
 */
public class SyslogAppender {

    private SyslogConfiguration configuration;
    private SyslogIF syslogInstance;
    private boolean initialized = false;

    /**
     * Constructor with configuration
     */
    public SyslogAppender(SyslogConfiguration configuration) {
        this.configuration = configuration;
        initialize();
    }

    /**
     * Initialize the syslog connection
     */
    private void initialize() {
        try {
            String protocol = configuration.getProtocol().toLowerCase();

            // Get syslog instance based on protocol
            syslogInstance = Syslog.getInstance(protocol);

            // Configure syslog instance
            syslogInstance.getConfig().setHost(configuration.getSyslogHost());
            syslogInstance.getConfig().setPort(configuration.getSyslogPort());
            syslogInstance.getConfig().setFacility(configuration.getFacility());
            syslogInstance.getConfig().setIdent(configuration.getAppName());

            initialized = true;
            System.out.println("Syslog appender initialized successfully: " + configuration);
        } catch (Exception e) {
            System.err.println("Failed to initialize syslog appender: " + e.getMessage());
            e.printStackTrace();
            initialized = false;
        }
    }

    /**
     * Log a message with DEBUG level
     */
    public void debug(String message) {
        log(SyslogLevel.DEBUG, message);
    }

    /**
     * Log a message with INFO level
     */
    public void info(String message) {
        log(SyslogLevel.INFO, message);
    }

    /**
     * Log a message with WARN level
     */
    public void warn(String message) {
        log(SyslogLevel.WARN, message);
    }

    /**
     * Log a message with ERROR level
     */
    public void error(String message) {
        log(SyslogLevel.ERROR, message);
    }

    /**
     * Log a message with ERROR level including exception
     */
    public void error(String message, Throwable throwable) {
        String fullMessage = message + " - Exception: " + throwable.getMessage();
        log(SyslogLevel.ERROR, fullMessage);
    }

    /**
     * Log a message with CRITICAL level
     */
    public void critical(String message) {
        log(SyslogLevel.CRITICAL, message);
    }

    /**
     * Core logging method
     */
    private void log(SyslogLevel level, String message) {
        if (!initialized) {
            System.err.println("Syslog appender not initialized. Message not sent: " + message);
            return;
        }

        try {
            String formattedMessage = formatMessage(level, message);

            switch (level) {
                case DEBUG:
                    syslogInstance.debug(formattedMessage);
                    break;
                case INFO:
                    syslogInstance.info(formattedMessage);
                    break;
                case WARN:
                    syslogInstance.warn(formattedMessage);
                    break;
                case ERROR:
                    syslogInstance.error(formattedMessage);
                    break;
                case CRITICAL:
                    syslogInstance.critical(formattedMessage);
                    break;
            }
        } catch (SyslogRuntimeException e) {
            System.err.println("Failed to send log to syslog server: " + e.getMessage());
        }
    }

    /**
     * Format the log message according to configuration
     */
    private String formatMessage(SyslogLevel level, String message) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timestamp = dateFormat.format(new Date());

        StringBuilder formattedMessage = new StringBuilder();

        if ("RFC5424".equals(configuration.getMessageFormat())) {
            // RFC5424 format
            formattedMessage.append("[")
                    .append(timestamp)
                    .append("] ")
                    .append("[").append(level.name()).append("] ")
                    .append("[").append(configuration.getAppName()).append("] ")
                    .append(message);
        } else {
            // RFC3164 format (legacy)
            formattedMessage.append(timestamp)
                    .append(" ")
                    .append(configuration.getHostname())
                    .append(" ")
                    .append(configuration.getAppName())
                    .append(": ")
                    .append(message);
        }

        return formattedMessage.toString();
    }

    /**
     * Flush any pending logs
     */
    public void flush() {
        if (initialized && syslogInstance != null) {
            syslogInstance.flush();
        }
    }

    /**
     * Shutdown the syslog appender
     */
    public void shutdown() {
        if (initialized && syslogInstance != null) {
            try {
                syslogInstance.flush();
                Syslog.shutdown();
                initialized = false;
                System.out.println("Syslog appender shutdown successfully");
            } catch (Exception e) {
                System.err.println("Error during syslog appender shutdown: " + e.getMessage());
            }
        }
    }

    /**
     * Enum for syslog severity levels
     */
    public enum SyslogLevel {
        DEBUG,
        INFO,
        WARN,
        ERROR,
        CRITICAL
    }

    /**
     * Check if appender is initialized
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Get current configuration
     */
    public SyslogConfiguration getConfiguration() {
        return configuration;
    }
}
