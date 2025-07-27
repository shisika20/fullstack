package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

/**
 * Main application class for JSON Server Monitor
 * This application monitors a server for JSON data and processes JSON files
 */
public class JsonServerMonitor {
    private static final Logger logger = LoggerFactory.getLogger(JsonServerMonitor.class);
    
    // Default configuration - modify these as needed
    private static final String DEFAULT_SERVER_URL = "http://localhost:8080/api/data.json";
    private static final String DEFAULT_WATCH_DIRECTORY = "./json_files";
    
    public static void main(String[] args) {
        logger.info("Starting JSON Server Monitor Application...");
        
        // Parse command line arguments or use defaults
        String serverUrl = getServerUrl(args);
        String watchDirectory = getWatchDirectory(args);
        
        logger.info("Configuration:");
        logger.info("  Server URL: {}", serverUrl);
        logger.info("  Watch Directory: {}", watchDirectory);
        
        // Create and start the server monitor
        ServerMonitor monitor = new ServerMonitor(serverUrl, watchDirectory);
        
        // Add shutdown hook to gracefully stop monitoring
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down JSON Server Monitor...");
            monitor.stopMonitoring();
        }));
        
        try {
            // Start monitoring
            monitor.startMonitoring();
            
            logger.info("JSON Server Monitor is running. Press Ctrl+C to stop.");
            
            // Keep the application running
            CountDownLatch latch = new CountDownLatch(1);
            
            // Wait for interrupt signal
            Thread.currentThread().setUncaughtExceptionHandler((thread, exception) -> {
                logger.error("Uncaught exception in main thread: {}", exception.getMessage(), exception);
                latch.countDown();
            });
            
            // Wait indefinitely until shutdown
            latch.await();
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.info("Application interrupted");
        } catch (Exception e) {
            logger.error("Error in main application: {}", e.getMessage(), e);
        } finally {
            monitor.stopMonitoring();
            logger.info("JSON Server Monitor stopped");
        }
    }
    
    /**
     * Get server URL from command line arguments or use default
     */
    private static String getServerUrl(String[] args) {
        if (args.length > 0) {
            return args[0];
        }
        
        // Check environment variable
        String envUrl = System.getenv("JSON_SERVER_URL");
        if (envUrl != null && !envUrl.trim().isEmpty()) {
            return envUrl;
        }
        
        return DEFAULT_SERVER_URL;
    }
    
    /**
     * Get watch directory from command line arguments or use default
     */
    private static String getWatchDirectory(String[] args) {
        if (args.length > 1) {
            return args[1];
        }
        
        // Check environment variable
        String envDir = System.getenv("JSON_WATCH_DIRECTORY");
        if (envDir != null && !envDir.trim().isEmpty()) {
            return envDir;
        }
        
        return DEFAULT_WATCH_DIRECTORY;
    }
    
    /**
     * Print usage information
     */
    private static void printUsage() {
        System.out.println("Usage: java -jar json-server-monitor.jar [server_url] [watch_directory]");
        System.out.println();
        System.out.println("Arguments:");
        System.out.println("  server_url      - URL of the server endpoint to monitor (default: " + DEFAULT_SERVER_URL + ")");
        System.out.println("  watch_directory - Directory to watch for JSON files (default: " + DEFAULT_WATCH_DIRECTORY + ")");
        System.out.println();
        System.out.println("Environment Variables:");
        System.out.println("  JSON_SERVER_URL      - Server URL to monitor");
        System.out.println("  JSON_WATCH_DIRECTORY - Directory to watch for JSON files");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -jar json-server-monitor.jar");
        System.out.println("  java -jar json-server-monitor.jar http://localhost:3000/data.json");
        System.out.println("  java -jar json-server-monitor.jar http://localhost:3000/data.json /tmp/json_files");
    }
}